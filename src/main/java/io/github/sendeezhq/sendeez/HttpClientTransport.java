package io.github.sendeezhq.sendeez;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Default {@link Transport}, backed by the JDK's built-in {@link HttpClient}. */
final class HttpClientTransport implements Transport {
    private final HttpClient client;
    private final Duration timeout;

    HttpClientTransport(Duration timeout) {
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public CompletableFuture<TransportResponse> call(
            String method, String url, Map<String, String> headers, byte[] body) {
        HttpRequest.BodyPublisher publisher =
                body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(body);
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(timeout).method(method, publisher);
        headers.forEach(builder::header);

        return client.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofByteArray())
                .thenApply(response -> new TransportResponse(
                        response.statusCode(), flattenHeaders(response.headers().map()), response.body()));
    }

    private static Map<String, String> flattenHeaders(Map<String, List<String>> raw) {
        Map<String, String> flat = new HashMap<>();
        raw.forEach((key, values) -> flat.put(key, values.isEmpty() ? "" : values.get(0)));
        return flat;
    }
}
