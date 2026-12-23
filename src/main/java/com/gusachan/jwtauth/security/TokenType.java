package com.gusachan.jwtauth.security;

/**
 * Distinguishes access tokens from refresh tokens via the {@code type} JWT claim,
 * so one cannot be substituted for the other.
 */
public enum TokenType {
    ACCESS,
    REFRESH
}
