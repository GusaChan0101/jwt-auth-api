package com.gusachan.jwtauth.exception;

/**
 * Thrown when registration is attempted with a username that already exists. Maps to HTTP 409.
 */
public class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException(String username) {
        super("Username already taken: " + username);
    }
}
