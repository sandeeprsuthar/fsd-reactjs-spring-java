package com.sandeeprsuthar.eventhub.service;

import com.sandeeprsuthar.eventhub.dto.Dtos.AuthResponse;
import com.sandeeprsuthar.eventhub.dto.Dtos.LoginRequest;
import com.sandeeprsuthar.eventhub.dto.Dtos.RegisterRequest;
import com.sandeeprsuthar.eventhub.exception.ApiException;
import com.sandeeprsuthar.eventhub.model.AppUser;
import com.sandeeprsuthar.eventhub.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sign-up and login. Login verifies the password with the AuthenticationManager, then issues a JWT.
 * Author: sandeeprsuthar
 */
@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;

    public AuthService(AppUserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager, TokenService tokens) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
    }

    public AuthResponse login(LoginRequest r) {
        try {
            authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(r.username(), r.password()));
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }
        return response(users.findByUsername(r.username()).orElseThrow());
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (users.existsByUsername(r.username())) throw new ApiException(HttpStatus.CONFLICT, "Username " + r.username() + " is already taken");
        AppUser user = users.save(new AppUser(r.username(), encoder.encode(r.password()), r.fullName(), r.branch(), AppUser.Role.STUDENT));
        return response(user);
    }

    private AuthResponse response(AppUser u) {
        return new AuthResponse(tokens.createToken(u), "Bearer", tokens.expirySeconds(), u.getUsername(), u.getFullName(), u.getRole().name());
    }
}
