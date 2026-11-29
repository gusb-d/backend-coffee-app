package com.example.backend.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponseDto(
        int status,
        String error,
        String message,
        Map<String, String> details,
        String timestamp
) {

    public static ErrorResponseDto of(HttpStatus status, String message) {
        return of(status, message, Map.of());
    }

    public static ErrorResponseDto of(HttpStatus status, String message, Map<String, String> details) {
        return new ErrorResponseDto(
                status.value(),
                status.getReasonPhrase(),
                message,
                details,
                Instant.now().toString());
    }
}
