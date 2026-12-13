package com.sandeeprsuthar.security.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lab 12 - Security configuration.
 *   SecurityFilterChain   which URLs need which authority (authorization API, URL level)
 *   @EnableMethodSecurity turns on @PreAuthorize / @PostAuthorize (authorization API, method level)
 *   PasswordEncoder       BCrypt hashing
 *   AuthenticationManager used by AuthController for an explicit login check
 * Author: sandeeprsuthar
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ObjectMapper json) throws Exception {
        http
                // a stateless REST API that uses HTTP Basic does not need CSRF tokens or an HTTP session
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/public/**", "/api/auth/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/courses/**").hasAuthority("course:read")
                        .requestMatchers(HttpMethod.POST, "/api/courses/**").hasAuthority("course:write")
                        .requestMatchers(HttpMethod.DELETE, "/api/courses/**").hasAuthority("course:delete")
                        .anyRequest().authenticated())                       // everything else: just logged in
                .httpBasic(basic -> basic.authenticationEntryPoint((req, res, ex) ->
                        write(res, json, 401, "Unauthorized", "Login required: send a valid username and password", req.getRequestURI())))
                .exceptionHandling(ex -> ex.accessDeniedHandler((req, res, e) ->
                        write(res, json, 403, "Forbidden", "You are logged in but do not have permission for this", req.getRequestURI())))
                .addFilterAfter(new AuditFilter(), BasicAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    /** prints the filters of the chain at start-up so you can see the "interceptor" order */
    @Bean
    CommandLineRunner printFilterChain(SecurityFilterChain chain) {
        return args -> {
            log.info("Security filter chain ({} filters):", chain.getFilters().size());
            for (int i = 0; i < chain.getFilters().size(); i++) {
                log.info("  {}. {}", i + 1, chain.getFilters().get(i).getClass().getSimpleName());
            }
        };
    }

    private static void write(HttpServletResponse res, ObjectMapper json, int status, String error, String message, String path)
            throws java.io.IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().withNano(0).toString());
        body.put("status", status);
        body.put("error", error);
        body.put("message", message);
        body.put("path", path);
        res.setStatus(status);
        res.setContentType("application/json");
        if (status == 401) res.setHeader("WWW-Authenticate", "Basic realm=\"course-portal\"");
        json.writeValue(res.getOutputStream(), body);
    }
}

/*
=================================== OUTPUT ===================================
Run: SecureCoursePortalApplication (IntelliJ) or mvn spring-boot:run, with MySQL running. Base URL http://localhost:8080
Users: admin/Admin@123, prof.mehta/Faculty@123, sandeep/Student@123, priya/Student@123
--------------------------------------------------------------------------------
Application console - the security filter chain printed at start-up:
  Security filter chain (13 filters):
    1. DisableEncodeUrlFilter
    2. WebAsyncManagerIntegrationFilter
    3. SecurityContextHolderFilter
    4. HeaderWriterFilter
    5. LogoutFilter
    6. BasicAuthenticationFilter
    7. AuditFilter
    8. RequestCacheAwareFilter
    9. SecurityContextHolderAwareRequestFilter
    10. AnonymousAuthenticationFilter
    11. SessionManagementFilter
    12. ExceptionTranslationFilter
    13. AuthorizationFilter

Requests (HTTP Basic credentials sent in the Authorization header):

### 1. Public endpoint - no login needed (permitAll)
> GET /api/public/info
< 200 application/json
  {
    "author": "sandeeprsuthar",
    "portal": "DDU Course Portal",
    "login": "HTTP Basic"
  }

### 2. Protected endpoint without credentials -> 401 Unauthorized (AuthenticationEntryPoint)
> GET /api/courses
< 401 application/json  WWW-Authenticate: Basic realm="course-portal"
  {
    "timestamp": "2026-12-13T13:56:47",
    "status": 401,
    "error": "Unauthorized",
    "message": "Login required: send a valid username and password",
    "path": "/api/courses"
  }

### 3. Wrong password -> 401   (the header value is only Base64 of username:password - encoding, not encryption, so use HTTPS in production)
> GET /api/courses   Authorization: Basic c2FuZGVlcDpndWVzczEyMw==
< 401 application/json
  {
    "timestamp": "2026-12-13T13:56:48",
    "status": 401,
    "error": "Unauthorized",
    "message": "Login required: send a valid username and password",
    "path": "/api/courses"
  }

### 4. Authentication API: explicit login with AuthenticationManager
> POST /api/auth/login
  request body: {"username": "sandeep", "password": "Student@123"}
< 200 application/json
  {
    "username": "sandeep",
    "authorities": [
      "ROLE_STUDENT",
      "course:read"
    ],
    "authenticated": true
  }

> POST /api/auth/login
  request body: {"username": "sandeep", "password": "wrong"}
< 401 application/json
  {
    "reason": "BadCredentialsException: Bad credentials",
    "authenticated": false
  }

### 5. SecurityContext of the logged-in user
> GET /api/me   Authorization: Basic cHJvZi5tZWh0YTpGYWN1bHR5QDEyMw==
< 200 application/json
  {
    "username": "prof.mehta",
    "authenticationType": "UsernamePasswordAuthenticationToken",
    "authorities": [
      "ROLE_FACULTY",
      "course:read",
      "course:write",
      "marks:write"
    ],
    "credentialsVisible": false,
    "threadHoldingContext": "http-nio-8080-exec-7"
  }

### 6. URL authorization: STUDENT may read courses (course:read) but not create (course:write) -> 403
> GET /api/courses   Authorization: Basic c2FuZGVlcDpTdHVkZW50QDEyMw==
< 200 application/json
  [
    {
      "id": 1,
      "code": "IT601",
      "title": "Full Stack Development",
      "createdBy": "prof.mehta"
    },
    {
      "id": 2,
      "code": "IT602",
      "title": "Machine Learning",
      "createdBy": "prof.mehta"
    }
  ]

> POST /api/courses   Authorization: Basic c2FuZGVlcDpTdHVkZW50QDEyMw==
  request body: {"code": "IT603", "title": "Cloud Computing"}
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:48",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/courses"
  }

### 7. FACULTY creates a course (course:write) but cannot delete it (course:delete is ADMIN only)
> POST /api/courses   Authorization: Basic cHJvZi5tZWh0YTpGYWN1bHR5QDEyMw==
  request body: {"code": "IT603", "title": "Cloud Computing"}
< 201 application/json
  {
    "id": 3,
    "code": "IT603",
    "title": "Cloud Computing",
    "createdBy": "prof.mehta"
  }

> DELETE /api/courses/3   Authorization: Basic cHJvZi5tZWh0YTpGYWN1bHR5QDEyMw==
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:48",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/courses/3"
  }

> DELETE /api/courses/3   Authorization: Basic YWRtaW46QWRtaW5AMTIz
< 204 

### 8. Method security @PreAuthorize: a student reads only his own marks
> GET /api/marks/sandeep   Authorization: Basic c2FuZGVlcDpTdHVkZW50QDEyMw==
< 200 application/json
  [
    {
      "courseCode": "IT601",
      "student": "sandeep",
      "marks": 86,
      "enteredBy": "prof.mehta"
    },
    {
      "courseCode": "IT602",
      "student": "sandeep",
      "marks": 78,
      "enteredBy": "prof.mehta"
    }
  ]

> GET /api/marks/priya   Authorization: Basic c2FuZGVlcDpTdHVkZW50QDEyMw==
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:49",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/marks/priya"
  }

> GET /api/marks/priya   Authorization: Basic cHJvZi5tZWh0YTpGYWN1bHR5QDEyMw==
< 200 application/json
  [
    {
      "courseCode": "IT601",
      "student": "priya",
      "marks": 91,
      "enteredBy": "prof.mehta"
    }
  ]

### 9. Method security: only marks:write (FACULTY) can enter marks
> PUT /api/marks/IT602/priya   Authorization: Basic cHJvZi5tZWh0YTpGYWN1bHR5QDEyMw==
  request body: {"marks": 88}
< 200 application/json
  {
    "courseCode": "IT602",
    "student": "priya",
    "marks": 88,
    "enteredBy": "prof.mehta"
  }

> PUT /api/marks/IT602/priya   Authorization: Basic cHJpeWE6U3R1ZGVudEAxMjM=
  request body: {"marks": 100}
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:49",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/marks/IT602/priya"
  }

> PUT /api/marks/IT602/priya   Authorization: Basic YWRtaW46QWRtaW5AMTIz
  request body: {"marks": 100}
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:49",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/marks/IT602/priya"
  }

### 10. Role-based URL /api/admin/** (ROLE_ADMIN only)
> GET /api/admin/users   Authorization: Basic cHJvZi5tZWh0YTpGYWN1bHR5QDEyMw==
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:49",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/admin/users"
  }

> GET /api/admin/users   Authorization: Basic YWRtaW46QWRtaW5AMTIz
< 200 application/json
  [
    {
      "fullName": "Portal Administrator",
      "enabled": true,
      "role": "ADMIN",
      "username": "admin"
    },
    {
      "fullName": "Prof. R. Mehta",
      "enabled": true,
      "role": "FACULTY",
      "username": "prof.mehta"
    },
    {
      "fullName": "Sandeep Suthar",
      "enabled": true,
      "role": "STUDENT",
      "username": "sandeep"
    },
    {
      "fullName": "Priya Shah",
      "enabled": true,
      "role": "STUDENT",
      "username": "priya"
    }
  ]

### 11. Register a new student, admin disables an account, disabled user cannot log in
> POST /api/auth/register
  request body: {"username": "rahul", "password": "Rahul@2026", "fullName": "Rahul Patel"}
< 201 application/json
  {
    "role": "STUDENT",
    "username": "rahul",
    "passwordStoredAs": "$2a$10$... (BCrypt hash, 60 chars)"
  }

> GET /api/me   Authorization: Basic cmFodWw6UmFodWxAMjAyNg==
< 200 application/json
  {
    "username": "rahul",
    "authenticationType": "UsernamePasswordAuthenticationToken",
    "authorities": [
      "ROLE_STUDENT",
      "course:read"
    ],
    "credentialsVisible": false,
    "threadHoldingContext": "http-nio-8080-exec-2"
  }

> PATCH /api/admin/users/admin/disable   Authorization: Basic YWRtaW46QWRtaW5AMTIz
< 403 application/json
  {
    "timestamp": "2026-12-13T13:56:50",
    "status": 403,
    "error": "Forbidden",
    "message": "You are logged in but do not have permission for this",
    "path": "/api/admin/users/admin/disable"
  }

> PATCH /api/admin/users/rahul/disable   Authorization: Basic YWRtaW46QWRtaW5AMTIz
< 200 application/json
  {
    "enabled": false,
    "username": "rahul"
  }

> GET /api/me   Authorization: Basic cmFodWw6UmFodWxAMjAyNg==
< 401 application/json
  {
    "timestamp": "2026-12-13T13:56:50",
    "status": 401,
    "error": "Unauthorized",
    "message": "Login required: send a valid username and password",
    "path": "/api/me"
  }

Application console - AuditFilter log (our filter runs after BasicAuthenticationFilter, so requests rejected there for bad credentials never reach it):
  Sample data: 4 users, 2 courses, 3 marks. Stored hash of sandeep's password: $2a$10$...
  AUDIT GET /api/public/info by anonymous -> 200
  AUDIT GET /api/courses by anonymous -> 401
  AUDIT POST /api/auth/login by anonymous -> 200
  AUDIT POST /api/auth/login by anonymous -> 401
  AUDIT GET /api/me by prof.mehta -> 200
  AUDIT GET /api/courses by sandeep -> 200
  AUDIT POST /api/courses by sandeep -> 403
  AUDIT POST /api/courses by prof.mehta -> 201
  AUDIT DELETE /api/courses/3 by prof.mehta -> 403
  AUDIT DELETE /api/courses/3 by admin -> 204
  AUDIT GET /api/marks/sandeep by sandeep -> 200
  AUDIT GET /api/marks/priya by sandeep -> 403
  AUDIT GET /api/marks/priya by prof.mehta -> 200
  AUDIT PUT /api/marks/IT602/priya by prof.mehta -> 200
  AUDIT PUT /api/marks/IT602/priya by priya -> 403
  AUDIT PUT /api/marks/IT602/priya by admin -> 403
  AUDIT GET /api/admin/users by prof.mehta -> 403
  AUDIT GET /api/admin/users by admin -> 200
  AUDIT POST /api/auth/register by anonymous -> 201
  AUDIT GET /api/me by rahul -> 200
  AUDIT PATCH /api/admin/users/admin/disable by admin -> 403
  AUDIT PATCH /api/admin/users/rahul/disable by admin -> 200

Table app_users in MySQL (passwords stored as BCrypt hashes):
  +------------+----------------------+---------+---------+
  | username   | password_hash_start  | role    | enabled |
  +------------+----------------------+---------+---------+
  | admin      | $2a$10$4k/6ogvTwuY2l | ADMIN   | yes     |
  | prof.mehta | $2a$10$1fcR7vIbb1tqo | FACULTY | yes     |
  | sandeep    | $2a$10$Snw1OQmx/TyMJ | STUDENT | yes     |
  | priya      | $2a$10$vjxpYE0sxQuzh | STUDENT | yes     |
  | rahul      | $2a$10$Pmz7a8jG5kikG | STUDENT | no      |
  +------------+----------------------+---------+---------+
*/
