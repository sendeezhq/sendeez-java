package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;

/** Payload for {@link Suppressions#create}. */
public record CreateSuppressionInput(
        String recipient, String reason, @SerializedName("expires_at") String expiresAt) {

    public CreateSuppressionInput(String recipient) {
        this(recipient, null, null);
    }
}
