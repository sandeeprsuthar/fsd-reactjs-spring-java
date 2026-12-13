package com.sandeeprsuthar.security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lab 12 - Spring Boot + Spring Security: a college course portal with three kinds of users.
 *
 *   ADMIN    manages users, can delete courses           (authorities: ROLE_ADMIN, course:read, course:write, course:delete, user:read)
 *   FACULTY  creates courses and enters marks            (authorities: ROLE_FACULTY, course:read, course:write, marks:write)
 *   STUDENT  views courses and ONLY their own marks       (authorities: ROLE_STUDENT, course:read)
 *
 * Spring Security architecture (every request passes through this before any controller):
 *
 *   HTTP request -> DelegatingFilterProxy -> FilterChainProxy -> SecurityFilterChain (ordered filters, "interceptor" pattern)
 *       ... -> BasicAuthenticationFilter  (reads "Authorization: Basic ...", calls AuthenticationManager)
 *                 AuthenticationManager -> DaoAuthenticationProvider -> UserDetailsService (MySQL) + PasswordEncoder (BCrypt)
 *                 success -> Authentication stored in the SecurityContext (SecurityContextHolder)
 *       ... -> AuditFilter (our own filter)
 *       ... -> ExceptionTranslationFilter  (401 if not logged in / 403 if not allowed)
 *       ... -> AuthorizationFilter        (URL rules from SecurityConfig)
 *   -> DispatcherServlet -> controller  (method rules: @PreAuthorize)
 * Author: sandeeprsuthar
 */
@SpringBootApplication
public class SecureCoursePortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureCoursePortalApplication.class, args);
    }
}
