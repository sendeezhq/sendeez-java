package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

/** Payload for {@link Emails#simulateEvent}. */
public record SimulateEventInput(
        String type,
        String recipient,
        @SerializedName("occurred_at") String occurredAt,
        String reason,
        Map<String, Object> metadata) {

    public SimulateEventInput(String type, String recipient) {
        this(type, recipient, null, null, null);
    }
}
