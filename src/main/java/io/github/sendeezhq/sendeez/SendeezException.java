package io.github.sendeezhq.sendeez;

import java.time.Duration;

/** Raised for any non-2xx response from the Sendeez API. */
public class SendeezException extends RuntimeException {
    private final int status;
    private final String type;
    private final String code;
    private final String param;
    private final String requestId;
    private final Object details;
    private final ErrorAction action;
    private final Duration retryAfter;

    SendeezException(int status, ErrorPayload payload, Duration retryAfter) {
        super(payload.message() != null ? payload.message() : "Sendeez request failed with HTTP " + status);
        this.status = status;
        this.type = payload.type() != null ? payload.type() : "api_error";
        this.code = payload.code() != null ? payload.code() : "unknown_error";
        this.param = payload.param();
        this.requestId = payload.requestId();
        this.details = payload.details();
        this.action = payload.action();
        this.retryAfter = retryAfter;
    }

    public int getStatus() {
        return status;
    }

    public String getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    public String getParam() {
        return param;
    }

    public String getRequestId() {
        return requestId;
    }

    public Object getDetails() {
        return details;
    }

    public ErrorAction getAction() {
        return action;
    }

    public Duration getRetryAfter() {
        return retryAfter;
    }
}
