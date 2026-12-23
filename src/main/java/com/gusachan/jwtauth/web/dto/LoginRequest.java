package com.gusachan.jwtauth.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for {@code POST /api/auth/login}.
 */
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}
