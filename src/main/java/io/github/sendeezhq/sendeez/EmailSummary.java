package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/** The trimmed representation returned by {@link Emails#list}. */
public record EmailSummary(
        String id,
        String object,
        String status,
        Address from,
        List<RecipientAddress> to,
        String subject,
        boolean sandboxed,
        @SerializedName("delivery_provider") String deliveryProvider,
        @SerializedName("domain_id") String domainId,
        @SerializedName("created_at") String createdAt) {}
