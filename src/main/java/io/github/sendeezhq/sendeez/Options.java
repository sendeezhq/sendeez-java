package io.github.sendeezhq.sendeez;

import java.time.Duration;

/** Optional overrides for {@link SendeezClient#SendeezClient(String, Options)}. */
public final class Options {
    public String baseUrl;
    public int maxRetries = 2;
    public Duration timeout = Duration.ofSeconds(30);
    public Transport transport;
}
