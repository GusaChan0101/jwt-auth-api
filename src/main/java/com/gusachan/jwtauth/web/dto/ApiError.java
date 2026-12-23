package com.gusachan.jwtauth.web.dto;

import java.time.Instant;

/**
 * Uniform JSON error body returned for every failure, instead of a stack trace.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message
) {
    public static ApiError of(int status, String error, String message) {
        return new ApiError(Instant.now(), status, error, message);
    }
}
