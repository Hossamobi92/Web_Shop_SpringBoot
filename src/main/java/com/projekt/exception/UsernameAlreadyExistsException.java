package com.projekt.exception;

public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException(String username) {
        super("Benutzername '" + username + "' ist bereits vergeben.");
    }
}
