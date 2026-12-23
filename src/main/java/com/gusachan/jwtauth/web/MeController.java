package com.gusachan.jwtauth.web;

import com.gusachan.jwtauth.domain.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Protected resource endpoints. Access is governed by the security filter chain:
 * {@code /api/me} requires any authenticated user, {@code /api/admin} requires role ADMIN.
 */
@RestController
public class MeController {

    @GetMapping("/api/me")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        Set<Role> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .map(Role::valueOf)
                .collect(Collectors.toSet());

        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(),
                "roles", roles));
    }

    @GetMapping("/api/admin")
    public ResponseEntity<Map<String, Object>> admin(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome, administrator.",
                "username", authentication.getName()));
    }
}
