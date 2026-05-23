package com.reembolso360.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldValidationError> fields
) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, List.of());
    }

    public static ApiError withFields(int status, String error, String message, String path, List<FieldValidationError> fields) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, fields);
    }
}
