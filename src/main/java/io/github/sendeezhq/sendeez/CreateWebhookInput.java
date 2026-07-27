package io.github.sendeezhq.sendeez;

import java.util.List;

/** Payload for {@link Webhooks#create}. */
public record CreateWebhookInput(String url, String description, List<String> events) {

    public CreateWebhookInput(String url) {
        this(url, null, null);
    }
}
