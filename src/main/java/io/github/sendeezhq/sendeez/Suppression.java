package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;

/** A recipient blocked from future sends. */
public record Suppression(
        String id,
        String object,
        String recipient,
        String reason,
        @SerializedName("source_email_id") String sourceEmailId,
        @SerializedName("expires_at") String expiresAt,
        @SerializedName("created_at") String createdAt,
        @SerializedName("updated_at") String updatedAt) {}
