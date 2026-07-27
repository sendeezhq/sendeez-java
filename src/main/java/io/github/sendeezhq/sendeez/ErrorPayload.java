package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;

/** Internal wire shape of the "error" object in a non-2xx response body. */
record ErrorPayload(
        String type,
        String code,
        String message,
        String param,
        @SerializedName("request_id") String requestId,
        Object details,
        ErrorAction action) {

    static ErrorPayload empty() {
        return new ErrorPayload(null, null, null, null, null, null, null);
    }
}
