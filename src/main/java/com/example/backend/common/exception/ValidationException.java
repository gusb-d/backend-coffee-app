package com.example.backend.common.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class ValidationException extends ApplicationException {

    private final Map<String, String> errors;

    public ValidationException(String message) {
        this(message, Map.of());
    }

    public ValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = Map.copyOf(errors);
    }
}
