package com.sandeeprsuthar.eventhub.controller;

import com.sandeeprsuthar.eventhub.dto.Dtos.AuthResponse;
import com.sandeeprsuthar.eventhub.dto.Dtos.LoginRequest;
import com.sandeeprsuthar.eventhub.dto.Dtos.RegisterRequest;
import com.sandeeprsuthar.eventhub.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/auth/login and /api/auth/register - both return a JWT.
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest r) {
        return auth.register(r);
    }
}
