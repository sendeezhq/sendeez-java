package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/** A Sendeez API key and its scopes. */
public record ApiKey(
        String id,
        String object,
        String name,
        String prefix,
        List<String> scopes,
        String status,
        String key,
        @SerializedName("last_used_at") String lastUsedAt,
        @SerializedName("expires_at") String expiresAt,
        @SerializedName("created_at") String createdAt,
        @SerializedName("updated_at") String updatedAt) {}
