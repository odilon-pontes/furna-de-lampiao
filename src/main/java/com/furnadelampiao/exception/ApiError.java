package com.furnadelampiao.exception;

import java.time.Instant;
import java.util.List;

/** Corpo padrão de erro devolvido pela API. */
public record ApiError(
        Instant timestamp,
        int status,
        String message,
        String path,
        List<ApiFieldError> fieldErrors) {

    public ApiError {
        fieldErrors = fieldErrors == null ? List.of() : List.copyOf(fieldErrors);
    }

    public static ApiError of(int status, String message, String path) {
        return new ApiError(Instant.now(), status, message, path, List.of());
    }

    public static ApiError of(int status, String message, String path, List<ApiFieldError> fieldErrors) {
        return new ApiError(Instant.now(), status, message, path, fieldErrors);
    }
}
