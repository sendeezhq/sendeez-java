package io.github.sendeezhq.sendeez;

import com.google.gson.Gson;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Client for the Sendeez transactional email API.
 *
 * <p>One dependency beyond the JDK: Gson, for JSON — Java's standard library has no JSON parser.
 * HTTP is done with the built-in {@link java.net.http.HttpClient}. Pass a fake {@link Transport}
 * to substitute a fake transport in tests, the same role as injecting fetch/opener/transport in
 * the other SDKs.
 *
 * <p>Every method is async, returning a {@link CompletableFuture}. A failed future completes
 * exceptionally with a {@link CompletionException} wrapping a {@link SendeezException}.
 */
public final class SendeezClient {
    private static final String DEFAULT_BASE_URL = "https://api.sendeez.com";

    private final String apiKey;
    private final String baseUrl;
    private final int maxRetries;
    private final Transport transport;
    private final Gson gson = new Gson();

    public final Emails emails;
    public final Domains domains;
    public final Suppressions suppressions;
    public final Webhooks webhooks;
    public final ApiKeys apiKeys;
    public final Admin admin;

    public SendeezClient(String apiKey) {
        this(apiKey, new Options());
    }

    public SendeezClient(String apiKey, Options options) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalArgumentException("Sendeez apiKey is required");
        }
        this.apiKey = apiKey;
        this.baseUrl = stripTrailingSlash(options.baseUrl != null ? options.baseUrl : DEFAULT_BASE_URL);
        this.maxRetries = options.maxRetries;
        this.transport = options.transport != null ? options.transport : new HttpClientTransport(options.timeout);

        this.emails = new Emails(this);
        this.domains = new Domains(this);
        this.suppressions = new Suppressions(this);
        this.webhooks = new Webhooks(this);
        this.apiKeys = new ApiKeys(this);
        this.admin = new Admin(this);
    }

    static String newIdempotencyKey() {
        return "sdk_" + UUID.randomUUID();
    }

    <T> CompletableFuture<T> request(
            String method, String path, Object body, Map<String, String> query, String idempotencyKey, Class<T> type) {
        return requestRaw(method, path, body, query, idempotencyKey, 0).thenApply(response -> {
            if (response.body() == null || response.body().length == 0) {
                return null;
            }
            return gson.fromJson(new String(response.body(), StandardCharsets.UTF_8), type);
        });
    }

    <T> CompletableFuture<T> requestGeneric(
            String method,
            String path,
            Object body,
            Map<String, String> query,
            String idempotencyKey,
            java.lang.reflect.Type type) {
        return requestRaw(method, path, body, query, idempotencyKey, 0).thenApply(response -> {
            if (response.body() == null || response.body().length == 0) {
                return null;
            }
            return gson.fromJson(new String(response.body(), StandardCharsets.UTF_8), type);
        });
    }

    CompletableFuture<Void> requestEmpty(
            String method, String path, Object body, Map<String, String> query, String idempotencyKey) {
        return requestRaw(method, path, body, query, idempotencyKey, 0).thenApply(response -> null);
    }

    private CompletableFuture<TransportResponse> requestRaw(
            String method, String path, Object body, Map<String, String> query, String idempotencyKey, int attempt) {
        String url = buildUrl(path, query);
        byte[] payload = body != null ? gson.toJson(body).getBytes(StandardCharsets.UTF_8) : null;
        Map<String, String> headers = buildHeaders(payload != null, idempotencyKey);

        return transport
                .call(method, url, headers, payload)
                .handle((response, throwable) -> {
                    if (throwable != null) {
                        boolean safeToRetry = "GET".equals(method) || idempotencyKey != null;
                        if (attempt >= maxRetries || !safeToRetry) {
                            throw wrap(throwable);
                        }
                        return retryAfterDelay(
                                backoff(attempt), () -> requestRaw(method, path, body, query, idempotencyKey, attempt + 1));
                    }

                    if (response.status() >= 200 && response.status() < 300) {
                        return CompletableFuture.completedFuture(response);
                    }

                    ErrorPayload errorPayload = parseErrorPayload(response.body());
                    Duration retryAfter = parseRetryAfter(response.header("Retry-After"));

                    if (attempt < maxRetries && retryable(method, idempotencyKey, response.status())) {
                        Duration delay = retryAfter != null ? retryAfter : backoff(attempt);
                        return retryAfterDelay(
                                delay, () -> requestRaw(method, path, body, query, idempotencyKey, attempt + 1));
                    }

                    throw new CompletionException(new SendeezException(response.status(), errorPayload, retryAfter));
                })
                .thenCompose(java.util.function.Function.identity());
    }

    private static CompletionException wrap(Throwable throwable) {
        return throwable instanceof CompletionException completionException
                ? completionException
                : new CompletionException(throwable);
    }

    private static <T> CompletableFuture<T> retryAfterDelay(Duration delay, Supplier<CompletableFuture<T>> next) {
        return CompletableFuture.supplyAsync(
                        () -> null, CompletableFuture.delayedExecutor(Math.max(delay.toMillis(), 0), TimeUnit.MILLISECONDS))
                .thenCompose(ignored -> next.get());
    }

    private String buildUrl(String path, Map<String, String> query) {
        StringBuilder url = new StringBuilder(baseUrl).append(path);
        if (query != null && !query.isEmpty()) {
            StringBuilder qs = new StringBuilder();
            query.forEach((key, value) -> {
                if (value != null) {
                    if (qs.length() > 0) {
                        qs.append('&');
                    }
                    qs.append(urlEncode(key)).append('=').append(urlEncode(value));
                }
            });
            if (qs.length() > 0) {
                url.append('?').append(qs);
            }
        }
        return url.toString();
    }

    private Map<String, String> buildHeaders(boolean hasBody, String idempotencyKey) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + apiKey);
        headers.put("Accept", "application/json");
        if (hasBody) {
            headers.put("Content-Type", "application/json");
        }
        if (idempotencyKey != null) {
            headers.put("Idempotency-Key", idempotencyKey);
        }
        return headers;
    }

    private ErrorPayload parseErrorPayload(byte[] body) {
        if (body == null || body.length == 0) {
            return ErrorPayload.empty();
        }
        try {
            ErrorEnvelope envelope = gson.fromJson(new String(body, StandardCharsets.UTF_8), ErrorEnvelope.class);
            return envelope != null && envelope.error() != null ? envelope.error() : ErrorPayload.empty();
        } catch (RuntimeException e) {
            return ErrorPayload.empty();
        }
    }

    private static boolean retryable(String method, String idempotencyKey, int status) {
        return ("GET".equals(method) || idempotencyKey != null) && (status == 429 || status >= 500);
    }

    private static Duration parseRetryAfter(String header) {
        if (header == null) {
            return null;
        }
        try {
            double seconds = Double.parseDouble(header);
            return Duration.ofMillis((long) (Math.min(seconds, 60) * 1000));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Duration backoff(int attempt) {
        return Duration.ofSeconds((long) Math.pow(2, attempt));
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    static String pathEncode(String value) {
        StringBuilder encoded = new StringBuilder(value.length());
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            char c = (char) (b & 0xFF);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || "-_.~".indexOf(c) >= 0) {
                encoded.append(c);
            } else {
                encoded.append('%').append(String.format("%02X", b & 0xFF));
            }
        }
        return encoded.toString();
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
