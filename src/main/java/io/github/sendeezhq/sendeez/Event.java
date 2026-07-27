package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

/** A delivery lifecycle event attached to an {@link Email}. */
public record Event(
        String id,
        String type,
        @SerializedName("email_id") String emailId,
        @SerializedName("recipient_id") String recipientId,
        String provider,
        Map<String, Object> metadata,
        @SerializedName("occurred_at") String occurredAt) {}
