package com.projekt.dto;

import com.projekt.model.User;

/**
 * Öffentliche Sicht auf einen Benutzer – ohne Passwort.
 */
public record UserResponse(Long id, String username, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole().name());
    }
}
