package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

/** Payload for {@link Emails#send}. */
public record SendEmailInput(
        Address from,
        List<Address> to,
        @SerializedName("reply_to") Address replyTo,
        String subject,
        String html,
        String text,
        Map<String, String> metadata) {

    public SendEmailInput(Address from, List<Address> to, String subject, String text) {
        this(from, to, null, subject, null, text, null);
    }
}
