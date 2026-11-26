package com.example.backend.exceptions;

public class ForbiddenException extends ApplicationException {

    public ForbiddenException(String message) {
        super(message);
    }
}
