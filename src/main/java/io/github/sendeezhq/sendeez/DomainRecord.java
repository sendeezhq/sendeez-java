package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;

/** One DNS record required to verify a {@link Domain}. */
public record DomainRecord(
        String id,
        String type,
        String name,
        String value,
        String purpose,
        String status,
        @SerializedName("last_checked_at") String lastCheckedAt) {}
