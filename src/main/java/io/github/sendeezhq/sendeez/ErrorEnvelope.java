package io.github.sendeezhq.sendeez;

/** Internal wire shape of a non-2xx response body: {@code {"error": {...}}}. */
record ErrorEnvelope(ErrorPayload error) {}
