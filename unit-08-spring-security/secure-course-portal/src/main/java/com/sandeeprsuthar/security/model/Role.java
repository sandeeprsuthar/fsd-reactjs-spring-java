package com.sandeeprsuthar.security.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.HashSet;
import java.util.Set;

/**
 * Roles and the fine-grained permissions (authorities) each role grants.
 *   hasRole('ADMIN')            checks the authority "ROLE_ADMIN"
 *   hasAuthority('course:write') checks a permission
 * Author: sandeeprsuthar
 */
public enum Role {
    ADMIN(Set.of("course:read", "course:write", "course:delete", "user:read")),
    FACULTY(Set.of("course:read", "course:write", "marks:write")),
    STUDENT(Set.of("course:read"));

    private final Set<String> permissions;

    Role(Set<String> permissions) {
        this.permissions = permissions;
    }

    public Set<GrantedAuthority> authorities() {
        Set<GrantedAuthority> set = new HashSet<>();
        set.add(new SimpleGrantedAuthority("ROLE_" + name()));
        permissions.forEach(p -> set.add(new SimpleGrantedAuthority(p)));
        return set;
    }
}
