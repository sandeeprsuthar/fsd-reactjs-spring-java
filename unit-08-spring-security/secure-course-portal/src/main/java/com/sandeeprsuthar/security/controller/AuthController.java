package com.sandeeprsuthar.security.controller;

import com.sandeeprsuthar.security.dto.Requests;
import com.sandeeprsuthar.security.model.AppUser;
import com.sandeeprsuthar.security.model.Role;
import com.sandeeprsuthar.security.repository.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Public endpoints (permitAll): sign up and an explicit login check.
 * login() shows the AUTHENTICATION API directly:
 *   unauthenticated token (username + password) -> AuthenticationManager.authenticate() -> authenticated token with authorities
 *   wrong password -> BadCredentialsException, disabled account -> DisabledException
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;

    public AuthController(AppUserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody Requests.Register r) {
        if (users.existsByUsername(r.username())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Username " + r.username() + " is taken"));
        }
        AppUser saved = users.save(new AppUser(r.username(), encoder.encode(r.password()), r.fullName(), Role.STUDENT));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("username", saved.getUsername(), "role", saved.getRole(),
                "passwordStoredAs", saved.getPassword().substring(0, 7) + "... (BCrypt hash, 60 chars)"));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody Requests.Login r) {
        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(r.username(), r.password());
        try {
            Authentication result = authenticationManager.authenticate(request);
            return ResponseEntity.ok(Map.of("authenticated", result.isAuthenticated(), "username", result.getName(),
                    "authorities", result.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("authenticated", false,
                    "reason", e.getClass().getSimpleName() + ": " + e.getMessage()));
        }
    }
}
