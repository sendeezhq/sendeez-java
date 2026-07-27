package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/** Payload for {@link ApiKeys#create}. */
public record CreateApiKeyInput(
        String name, List<String> scopes, @SerializedName("expires_at") String expiresAt) {

    public CreateApiKeyInput(String name, List<String> scopes) {
        this(name, scopes, null);
    }
}
