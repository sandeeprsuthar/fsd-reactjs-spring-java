package com.sandeeprsuthar.security.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * /api/public/info is open to everyone; /api/me needs any logged-in user.
 * /api/me reads the SecurityContext in two ways: SecurityContextHolder (anywhere in the code)
 * and @AuthenticationPrincipal (injected by Spring MVC).
 * Author: sandeeprsuthar
 */
@RestController
public class PortalController {

    @GetMapping("/api/public/info")
    public Map<String, String> info() {
        return Map.of("portal", "DDU Course Portal", "login", "HTTP Basic", "author", "sandeeprsuthar");
    }

    @GetMapping("/api/me")
    public Map<String, Object> me(@AuthenticationPrincipal UserDetails principal) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", principal.getUsername());
        body.put("authenticationType", auth.getClass().getSimpleName());
        body.put("authorities", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList());
        body.put("credentialsVisible", auth.getCredentials() != null);       // erased after login for safety
        body.put("threadHoldingContext", Thread.currentThread().getName());
        return body;
    }
}
