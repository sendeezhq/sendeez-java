package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

/** The full representation returned by {@link Emails#send}/{@link Emails#retrieve}. */
public record Email(
        String id,
        String object,
        String status,
        Address from,
        List<RecipientAddress> to,
        String subject,
        Map<String, String> metadata,
        boolean sandboxed,
        @SerializedName("delivery_provider") String deliveryProvider,
        @SerializedName("domain_id") String domainId,
        List<Event> events,
        @SerializedName("created_at") String createdAt,
        @SerializedName("updated_at") String updatedAt) {}
