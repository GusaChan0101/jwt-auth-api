package com.gusachan.jwtauth.web.dto;

/**
 * Response body carrying issued JWTs.
 *
 * @param accessToken  short-lived token used to authenticate API calls
 * @param refreshToken longer-lived token used only to mint new access tokens
 * @param tokenType    always {@code Bearer}
 * @param expiresIn    access token lifetime in seconds
 */
public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
    public static TokenResponse of(String accessToken, String refreshToken, long expiresIn) {
        return new TokenResponse(accessToken, refreshToken, "Bearer", expiresIn);
    }
}
