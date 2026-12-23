package com.gusachan.jwtauth.web.dto;

import com.gusachan.jwtauth.domain.Role;

import java.util.Set;

/**
 * Public view of a user, returned by {@code POST /api/auth/register} and {@code GET /api/me}.
 */
public record UserResponse(
        String username,
        Set<Role> roles
) {
}
