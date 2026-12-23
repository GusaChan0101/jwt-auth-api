package com.gusachan.jwtauth.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for {@code POST /api/auth/refresh}.
 */
public record RefreshRequest(
        @NotBlank String refreshToken
) {
}
