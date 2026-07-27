package io.github.sendeezhq.sendeez;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class Domains {
    private final SendeezClient client;

    Domains(SendeezClient client) {
        this.client = client;
    }

    public CompletableFuture<Domain> create(String name) {
        return client.request("POST", "/v1/domains", Map.of("name", name), null, null, Domain.class);
    }

    public CompletableFuture<ListResponse<Domain>> list() {
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(ListResponse.class, Domain.class).getType();
        return client.requestGeneric("GET", "/v1/domains", null, null, null, type);
    }

    public CompletableFuture<Domain> retrieve(String id) {
        return client.request("GET", "/v1/domains/" + SendeezClient.pathEncode(id), null, null, null, Domain.class);
    }

    public CompletableFuture<Domain> verify(String id) {
        return client.request(
                "POST", "/v1/domains/" + SendeezClient.pathEncode(id) + "/verify", null, null, null, Domain.class);
    }

    public CompletableFuture<Void> remove(String id) {
        return client.requestEmpty("DELETE", "/v1/domains/" + SendeezClient.pathEncode(id), null, null, null);
    }
}
