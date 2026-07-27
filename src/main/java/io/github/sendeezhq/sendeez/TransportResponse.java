package io.github.sendeezhq.sendeez;

import java.util.Map;

/** A raw HTTP response as seen by {@link SendeezClient}, independent of the {@link Transport}. */
public record TransportResponse(int status, Map<String, String> headers, byte[] body) {

    String header(String name) {
        for (var entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                return entry.getValue();
            }
        }
        return null;
    }
}
