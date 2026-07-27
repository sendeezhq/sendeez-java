package io.github.sendeezhq.sendeez;

/** A To-list entry annotated with per-recipient status. */
public record RecipientAddress(String email, String name, String status) {}
