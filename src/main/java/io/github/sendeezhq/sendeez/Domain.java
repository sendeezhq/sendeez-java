package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/** A sending domain and its verification state. */
public record Domain(
        String id,
        String object,
        String name,
        String status,
        String provider,
        @SerializedName("mail_from_domain") String mailFromDomain,
        List<DomainRecord> records,
        @SerializedName("last_checked_at") String lastCheckedAt,
        @SerializedName("verified_at") String verifiedAt,
        @SerializedName("created_at") String createdAt,
        @SerializedName("updated_at") String updatedAt) {}
