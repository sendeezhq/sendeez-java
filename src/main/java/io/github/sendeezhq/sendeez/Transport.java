package io.github.sendeezhq.sendeez;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * The HTTP transport a {@link SendeezClient} sends requests through.
 *
 * <p>The default implementation uses {@link java.net.http.HttpClient}. Substitute a fake
 * implementation in tests — the same role as injecting fetch/opener/transport in the other SDKs.
 */
public interface Transport {
    CompletableFuture<TransportResponse> call(String method, String url, Map<String, String> headers, byte[] body);
}
