package io.github.sendeezhq.sendeez;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/** A paginated collection response. */
public record ListResponse<T>(
        String object,
        List<T> data,
        @SerializedName("has_more") boolean hasMore,
        @SerializedName("next_cursor") String nextCursor) {}
