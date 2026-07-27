package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/** A registered outbound webhook destination. */
public record WebhookEndpoint(
        String id,
        String object,
        String url,
        String description,
        List<String> events,
        boolean enabled,
        String secret,
        @SerializedName("created_at") String createdAt,
        @SerializedName("updated_at") String updatedAt) {}
