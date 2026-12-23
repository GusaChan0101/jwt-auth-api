package com.gusachan.jwtauth.exception;

/**
 * Thrown when login fails or a refresh token is invalid. Maps to HTTP 401.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
