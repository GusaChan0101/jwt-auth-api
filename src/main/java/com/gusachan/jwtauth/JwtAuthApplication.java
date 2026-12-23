package com.gusachan.jwtauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Entry point for the stateless JWT authentication REST API.
 *
 * <p>The default {@link UserDetailsServiceAutoConfiguration} is excluded because
 * authentication is JWT-based; this avoids Spring seeding a throwaway in-memory user
 * and logging a generated password on startup.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class JwtAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtAuthApplication.class, args);
    }
}
