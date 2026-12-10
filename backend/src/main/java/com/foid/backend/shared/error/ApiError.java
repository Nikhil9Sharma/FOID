package com.foid.backend.shared.error;

import java.time.Instant;
import java.util.Map;

public record ApiError(boolean success, String message, Map<String, String> errors, Instant timestamp) {

    public static ApiError of(String message) {
        return new ApiError(false, message, Map.of(), Instant.now());
    }
}