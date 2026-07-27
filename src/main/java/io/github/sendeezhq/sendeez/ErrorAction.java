package io.github.sendeezhq.sendeez;

/** An agent- or UI-actionable follow-up attached to some errors. */
public record ErrorAction(String type, String url) {}
