package com.gusachan.jwtauth.service;

import com.gusachan.jwtauth.domain.Role;
import com.gusachan.jwtauth.domain.User;
import com.gusachan.jwtauth.exception.DuplicateUsernameException;
import com.gusachan.jwtauth.exception.InvalidCredentialsException;
import com.gusachan.jwtauth.repository.UserRepository;
import com.gusachan.jwtauth.security.JwtService;
import com.gusachan.jwtauth.security.TokenType;
import com.gusachan.jwtauth.web.dto.TokenResponse;
import com.gusachan.jwtauth.web.dto.UserResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Core authentication use cases: registration, login, and access-token refresh.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(String username, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException(username);
        }
        User user = new User(username, passwordEncoder.encode(rawPassword), Set.of(Role.USER));
        User saved = userRepository.save(user);
        return new UserResponse(saved.getUsername(), saved.getRoles());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password."));
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password.");
        }
        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        final Claims claims;
        try {
            claims = jwtService.parseAndRequireType(refreshToken, TokenType.REFRESH);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidCredentialsException("Invalid or expired refresh token.");
        }
        User user = userRepository.findByUsername(claims.getSubject())
                .orElseThrow(() -> new InvalidCredentialsException("Unknown subject in refresh token."));
        return issueTokens(user);
    }

    private TokenResponse issueTokens(User user) {
        String access = jwtService.generateAccessToken(user);
        String refresh = jwtService.generateRefreshToken(user);
        return TokenResponse.of(access, refresh, jwtService.getAccessTtlSeconds());
    }
}
