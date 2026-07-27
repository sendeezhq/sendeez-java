package io.github.sendeezhq.sendeez;

/** An email participant (sender, recipient, or reply-to). */
public record Address(String email, String name) {
    public Address(String email) {
        this(email, null);
    }
}
