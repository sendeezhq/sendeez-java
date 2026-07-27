package io.github.sendeezhq.sendeez;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class SendeezClientTest {

    private interface Responder {
        TransportResponse respond(String method, String url, Map<String, String> headers, byte[] body);
    }

    private static final class FakeTransport implements Transport {
        private final Responder responder;
        volatile Map<String, String> lastHeaders;

        FakeTransport(Responder responder) {
            this.responder = responder;
        }

        @Override
        public CompletableFuture<TransportResponse> call(
                String method, String url, Map<String, String> headers, byte[] body) {
            lastHeaders = headers;
            return CompletableFuture.completedFuture(responder.respond(method, url, headers, body));
        }
    }

    private static TransportResponse jsonResponse(int status, String json) {
        return jsonResponse(status, json, Map.of());
    }

    private static TransportResponse jsonResponse(int status, String json, Map<String, String> headers) {
        return new TransportResponse(status, headers, json.getBytes(StandardCharsets.UTF_8));
    }

    private static SendEmailInput sampleInput(String toEmail) {
        return new SendEmailInput(new Address("hello@example.com"), List.of(new Address(toEmail)), "Hello", "Hello");
    }

    private static SendeezClient clientWith(Transport transport, int maxRetries) {
        Options options = new Options();
        options.transport = transport;
        options.maxRetries = maxRetries;
        return new SendeezClient("sendeez_example_secret", options);
    }

    private static SendeezException unwrapSendeezException(Throwable t) {
        Throwable current = t;
        while (current != null) {
            if (current instanceof SendeezException sendeezException) {
                return sendeezException;
            }
            current = current.getCause();
        }
        fail("expected a SendeezException in the cause chain, got: " + t);
        throw new AssertionError("unreachable");
    }

    @Test
    void sendSetsAuthHeaderAndGeneratesIdempotencyKey() {
        FakeTransport transport = new FakeTransport((method, url, headers, body) -> jsonResponse(
                200,
                "{\"id\":\"em_123\",\"object\":\"email\",\"status\":\"queued\","
                        + "\"from\":{\"email\":\"hello@example.com\"},"
                        + "\"to\":[{\"email\":\"developer@example.com\",\"status\":\"queued\"}],"
                        + "\"subject\":\"Hello\",\"delivery_provider\":\"ses\","
                        + "\"created_at\":\"2026-01-01T00:00:00Z\",\"updated_at\":\"2026-01-01T00:00:00Z\"}"));
        SendeezClient client = clientWith(transport, 0);

        client.emails.send(sampleInput("developer@example.com")).join();

        assertEquals("Bearer sendeez_example_secret", transport.lastHeaders.get("Authorization"));
        assertTrue(transport.lastHeaders.get("Idempotency-Key").startsWith("sdk_"));
    }

    @Test
    void sendThrowsStructuredApiError() {
        FakeTransport transport = new FakeTransport((method, url, headers, body) -> jsonResponse(
                422,
                "{\"error\":{\"type\":\"invalid_request_error\",\"code\":\"recipient_suppressed\","
                        + "\"message\":\"Recipient is suppressed.\",\"request_id\":\"req_123\"}}"));
        SendeezClient client = clientWith(transport, 0);

        CompletionException thrown = assertThrows(
                CompletionException.class,
                () -> client.emails.send(sampleInput("blocked@example.com")).join());

        SendeezException error = unwrapSendeezException(thrown);
        assertEquals(422, error.getStatus());
        assertEquals("recipient_suppressed", error.getCode());
        assertEquals("req_123", error.getRequestId());
    }

    @Test
    void retriesSafeGetRequestsAfterServerFailure() {
        AtomicInteger calls = new AtomicInteger();
        FakeTransport transport = new FakeTransport((method, url, headers, body) -> {
            if (calls.incrementAndGet() == 1) {
                return jsonResponse(503, "{\"error\":{\"code\":\"internal_error\"}}", Map.of("Retry-After", "0"));
            }
            return jsonResponse(200, "{\"object\":\"list\",\"data\":[],\"has_more\":false,\"next_cursor\":null}");
        });
        SendeezClient client = clientWith(transport, 1);

        ListResponse<EmailSummary> result = client.emails.list(null, null).join();

        assertEquals("list", result.object());
        assertTrue(result.data().isEmpty());
        assertEquals(2, calls.get());
    }

    @Test
    void doesNotRetryUnsafeMutationWithoutIdempotencyKey() {
        AtomicInteger calls = new AtomicInteger();
        FakeTransport transport = new FakeTransport((method, url, headers, body) -> {
            calls.incrementAndGet();
            return jsonResponse(503, "{\"error\":{\"code\":\"internal_error\"}}");
        });
        SendeezClient client = clientWith(transport, 2);

        assertThrows(CompletionException.class, () -> client.domains.create("example.com").join());
        assertEquals(1, calls.get());
    }
}
