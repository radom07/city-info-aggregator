package com.adrian.weatherservice.dto;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record ErrorDto(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp
) {
    public static ErrorDto of(HttpStatus status, String message, String path) {
        return new ErrorDto(
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                Instant.now()
        );
    }
}
