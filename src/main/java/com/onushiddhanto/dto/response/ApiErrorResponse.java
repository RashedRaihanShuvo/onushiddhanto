package com.onushiddhanto.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * Uniform error body returned by {@code GlobalExceptionHandler}.
 *
 * @param timestamp   when the error occurred
 * @param status      HTTP status code
 * @param error       short HTTP reason phrase
 * @param message     human-readable (Bangla) message
 * @param path        request path that produced the error
 * @param fieldErrors per-field validation messages (omitted when empty)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, null);
    }

    public static ApiErrorResponse of(int status, String error, String message,
                                      String path, Map<String, String> fieldErrors) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, fieldErrors);
    }
}
