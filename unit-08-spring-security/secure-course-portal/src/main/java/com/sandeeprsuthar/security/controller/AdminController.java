package com.sandeeprsuthar.security.controller;

import com.sandeeprsuthar.security.repository.AppUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * /api/admin/** is restricted to ROLE_ADMIN by the URL rule; disable() adds a second, method-level check
 * (defence in depth) that also forbids an admin from disabling his/her own account.
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminController {

    private final AppUserRepository users;

    public AdminController(AppUserRepository users) {
        this.users = users;
    }

    @GetMapping
    public List<Map<String, Object>> all() {
        return users.findAll().stream()
                .map(u -> Map.<String, Object>of("username", u.getUsername(), "fullName", u.getFullName(), "role", u.getRole(), "enabled", u.isEnabled()))
                .toList();
    }

    @PatchMapping("/{username}/disable")
    @PreAuthorize("hasAuthority('user:read') and #username != authentication.name")
    public ResponseEntity<Map<String, Object>> disable(@PathVariable String username) {
        return users.findByUsername(username).map(u -> {
            u.setEnabled(false);
            users.save(u);
            return ResponseEntity.ok(Map.<String, Object>of("username", username, "enabled", false));
        }).orElse(ResponseEntity.notFound().build());
    }
}
