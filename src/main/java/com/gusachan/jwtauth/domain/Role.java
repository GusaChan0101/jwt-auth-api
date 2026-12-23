package com.gusachan.jwtauth.domain;

/**
 * Application roles. Spring Security authorities are derived as {@code ROLE_<name>}.
 */
public enum Role {
    USER,
    ADMIN
}
