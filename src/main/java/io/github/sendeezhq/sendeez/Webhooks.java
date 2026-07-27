package io.github.sendeezhq.sendeez;

import java.util.concurrent.CompletableFuture;

public final class Webhooks {
    private final SendeezClient client;

    Webhooks(SendeezClient client) {
        this.client = client;
    }

    public CompletableFuture<WebhookEndpoint> create(CreateWebhookInput input) {
        return client.request("POST", "/v1/webhooks", input, null, null, WebhookEndpoint.class);
    }

    public CompletableFuture<ListResponse<WebhookEndpoint>> list() {
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(ListResponse.class, WebhookEndpoint.class).getType();
        return client.requestGeneric("GET", "/v1/webhooks", null, null, null, type);
    }

    public CompletableFuture<WebhookEndpoint> retrieve(String id) {
        return client.request(
                "GET", "/v1/webhooks/" + SendeezClient.pathEncode(id), null, null, null, WebhookEndpoint.class);
    }

    public CompletableFuture<Void> test(String id) {
        return client.requestEmpty("POST", "/v1/webhooks/" + SendeezClient.pathEncode(id) + "/test", null, null, null);
    }

    public CompletableFuture<ListResponse<Object>> deliveries(String id) {
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(ListResponse.class, Object.class).getType();
        return client.requestGeneric(
                "GET", "/v1/webhooks/" + SendeezClient.pathEncode(id) + "/deliveries", null, null, null, type);
    }

    public CompletableFuture<Void> remove(String id) {
        return client.requestEmpty("DELETE", "/v1/webhooks/" + SendeezClient.pathEncode(id), null, null, null);
    }
}
