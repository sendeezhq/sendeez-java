package io.github.sendeezhq.sendeez;

import java.util.concurrent.CompletableFuture;

public final class Suppressions {
    private final SendeezClient client;

    Suppressions(SendeezClient client) {
        this.client = client;
    }

    public CompletableFuture<Suppression> create(CreateSuppressionInput input) {
        return client.request("POST", "/v1/suppressions", input, null, null, Suppression.class);
    }

    public CompletableFuture<ListResponse<Suppression>> list() {
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(ListResponse.class, Suppression.class).getType();
        return client.requestGeneric("GET", "/v1/suppressions", null, null, null, type);
    }

    public CompletableFuture<Void> remove(String id) {
        return client.requestEmpty("DELETE", "/v1/suppressions/" + SendeezClient.pathEncode(id), null, null, null);
    }
}
