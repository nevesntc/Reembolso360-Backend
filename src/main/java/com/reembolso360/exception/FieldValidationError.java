package com.reembolso360.exception;

public record FieldValidationError(
        String field,
        String message
) {
}
