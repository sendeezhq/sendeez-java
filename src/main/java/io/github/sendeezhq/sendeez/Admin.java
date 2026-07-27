package io.github.sendeezhq.sendeez;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class Admin {
    private final SendeezClient client;

    Admin(SendeezClient client) {
        this.client = client;
    }

    public CompletableFuture<Map<String, Object>> diagnostics() {
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(Map.class, String.class, Object.class).getType();
        return client.requestGeneric("GET", "/v1/admin/diagnostics", null, null, null, type);
    }
}
