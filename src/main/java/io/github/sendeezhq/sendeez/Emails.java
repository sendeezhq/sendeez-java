package io.github.sendeezhq.sendeez;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class Emails {
    private final SendeezClient client;

    Emails(SendeezClient client) {
        this.client = client;
    }

    public CompletableFuture<Email> send(SendEmailInput input) {
        return send(input, null);
    }

    public CompletableFuture<Email> send(SendEmailInput input, String idempotencyKey) {
        String key = idempotencyKey != null ? idempotencyKey : SendeezClient.newIdempotencyKey();
        return client.request("POST", "/v1/emails", input, null, key, Email.class);
    }

    public CompletableFuture<Email> retrieve(String id) {
        return client.request("GET", "/v1/emails/" + SendeezClient.pathEncode(id), null, null, null, Email.class);
    }

    public CompletableFuture<ListResponse<EmailSummary>> list(Integer limit, String after) {
        Map<String, String> query = new HashMap<>();
        if (limit != null) {
            query.put("limit", String.valueOf(limit));
        }
        if (after != null) {
            query.put("after", after);
        }
        java.lang.reflect.Type type =
                com.google.gson.reflect.TypeToken.getParameterized(ListResponse.class, EmailSummary.class).getType();
        return client.requestGeneric("GET", "/v1/emails", null, query, null, type);
    }

    public CompletableFuture<Event> simulateEvent(String emailId, SimulateEventInput input) {
        return simulateEvent(emailId, input, null);
    }

    public CompletableFuture<Event> simulateEvent(String emailId, SimulateEventInput input, String idempotencyKey) {
        String key = idempotencyKey != null ? idempotencyKey : SendeezClient.newIdempotencyKey();
        return client.request(
                "POST", "/v1/emails/" + SendeezClient.pathEncode(emailId) + "/events", input, null, key, Event.class);
    }
}
