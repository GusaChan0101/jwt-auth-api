package com.gusachan.jwtauth.config;

import com.gusachan.jwtauth.domain.Role;
import com.gusachan.jwtauth.domain.User;
import com.gusachan.jwtauth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Seeds a default administrator account on startup if it does not already exist.
 * The admin password is read from {@code security.seed.admin-password} (overridable by env var);
 * change it in any real deployment.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${security.seed.admin-username}") String adminUsername,
                      @Value("${security.seed.admin-password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }
        User admin = new User(
                adminUsername,
                passwordEncoder.encode(adminPassword),
                Set.of(Role.ADMIN, Role.USER));
        userRepository.save(admin);
        log.info("Seeded default admin user '{}' (change the password in production).", adminUsername);
    }
}
