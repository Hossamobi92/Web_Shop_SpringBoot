package com.projekt.dto;

/**
 * Antwort nach erfolgreichem Login: JWT plus Basisdaten des Benutzers.
 */
public record AuthResponse(String token, String username, String role) {
}
