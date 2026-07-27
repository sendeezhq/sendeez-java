package io.github.sendeezhq.sendeez;

import java.util.concurrent.CompletableFuture;

public final class ApiKeys {
    private final SendeezClient client;

    ApiKeys(SendeezClient client) {
        this.client = client;
    }

    public CompletableFuture<ApiKey> create(CreateApiKeyInput input) {
        return client.request("POST", "/v1/api-keys", input, null, null, ApiKey.class);
    }

    public CompletableFuture<ListResponse<ApiKey>> list() {
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(ListResponse.class, ApiKey.class).getType();
        return client.requestGeneric("GET", "/v1/api-keys", null, null, null, type);
    }

    public CompletableFuture<ApiKey> rotate(String id) {
        return client.request(
                "POST", "/v1/api-keys/" + SendeezClient.pathEncode(id) + "/rotate", null, null, null, ApiKey.class);
    }

    public CompletableFuture<Void> remove(String id) {
        return client.requestEmpty("DELETE", "/v1/api-keys/" + SendeezClient.pathEncode(id), null, null, null);
    }
}
