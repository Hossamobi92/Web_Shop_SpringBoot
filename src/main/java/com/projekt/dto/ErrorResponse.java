package com.projekt.dto;

import java.time.Instant;
import java.util.List;

/**
 * Einheitliches Fehlerformat für alle Fehlerantworten der API.
 */
public record ErrorResponse(int status, String error, List<String> errors, Instant timestamp) {

    public static ErrorResponse of(int status, String error, List<String> errors) {
        return new ErrorResponse(status, error, errors, Instant.now());
    }

    public static ErrorResponse of(int status, String error, String message) {
        return of(status, error, List.of(message));
    }
}
