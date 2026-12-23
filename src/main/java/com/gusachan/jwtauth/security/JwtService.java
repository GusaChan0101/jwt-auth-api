package com.gusachan.jwtauth.security;

import com.gusachan.jwtauth.domain.Role;
import com.gusachan.jwtauth.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Creates and validates HS256-signed JWTs. Access and refresh tokens are
 * distinguished by a {@code type} claim so they can never be used interchangeably.
 */
@Service
public class JwtService {

    private static final String CLAIM_TYPE = "type";
    private static final String CLAIM_ROLES = "roles";

    private final SecretKey signingKey;
    private final long accessTtlSeconds;
    private final long refreshTtlSeconds;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.access-token-ttl-seconds}") long accessTtlSeconds,
            @Value("${security.jwt.refresh-token-ttl-seconds}") long refreshTtlSeconds) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "security.jwt.secret must be at least 32 bytes for HS256; got " + keyBytes.length);
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTtlSeconds = accessTtlSeconds;
        this.refreshTtlSeconds = refreshTtlSeconds;
    }

    public long getAccessTtlSeconds() {
        return accessTtlSeconds;
    }

    public String generateAccessToken(User user) {
        List<String> roles = user.getRoles().stream().map(Enum::name).collect(Collectors.toList());
        return buildToken(user.getUsername(), TokenType.ACCESS, accessTtlSeconds, roles);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user.getUsername(), TokenType.REFRESH, refreshTtlSeconds, null);
    }

    private String buildToken(String subject, TokenType type, long ttlSeconds, List<String> roles) {
        Instant now = Instant.now();
        var builder = Jwts.builder()
                .subject(subject)
                .claim(CLAIM_TYPE, type.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(signingKey);
        if (roles != null) {
            builder.claim(CLAIM_ROLES, roles);
        }
        return builder.compact();
    }

    /**
     * Parses and verifies a token, enforcing that its {@code type} claim matches {@code expected}.
     *
     * @throws io.jsonwebtoken.JwtException if the signature is invalid, the token is expired,
     *                                      or the type does not match.
     */
    public Claims parseAndRequireType(String token, TokenType expected) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);
        Claims claims = jws.getPayload();
        String actualType = claims.get(CLAIM_TYPE, String.class);
        if (!expected.name().equals(actualType)) {
            throw new io.jsonwebtoken.JwtException(
                    "Expected a " + expected + " token but received " + actualType);
        }
        return claims;
    }

    @SuppressWarnings("unchecked")
    public Set<Role> extractRoles(Claims claims) {
        Object raw = claims.get(CLAIM_ROLES);
        if (raw instanceof List<?> list) {
            return list.stream()
                    .map(Object::toString)
                    .map(Role::valueOf)
                    .collect(Collectors.toSet());
        }
        return Set.of();
    }
}
