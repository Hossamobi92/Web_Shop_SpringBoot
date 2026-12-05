package com.projekt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Daten für die Registrierung. Die Rolle kann hier bewusst NICHT gesetzt werden.
 */
public record RegisterRequest(
        @NotBlank(message = "Benutzername darf nicht leer sein.")
        @Size(min = 3, max = 50, message = "Benutzername muss 3 bis 50 Zeichen lang sein.")
        String username,

        @NotBlank(message = "Passwort darf nicht leer sein.")
        @Size(min = 6, max = 100, message = "Passwort muss mindestens 6 Zeichen lang sein.")
        String password
) {
}
