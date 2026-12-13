package com.sandeeprsuthar.eventhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Capstone - Campus Event Hub (back end).
 * Students browse college events (hackathons, workshops, fests), log in, register for seats and cancel;
 * the admin creates events and sees attendee lists. The React front end (event-hub-frontend) calls this API.
 *
 *   React (Vite, Redux Toolkit, axios)  --JSON + "Authorization: Bearer <JWT>"-->  Spring Boot REST API  --JPA-->  MySQL
 *
 * Login flow with JWT (JSON Web Token):
 *   1. POST /api/auth/login {username, password}  -> AuthenticationManager checks BCrypt password
 *   2. server signs a token (HS256) containing the username, role and expiry and returns it
 *   3. React keeps the token and sends it in the Authorization header with every request
 *   4. BearerTokenAuthenticationFilter verifies the signature + expiry -> SecurityContext -> @PreAuthorize rules
 *   No HTTP session is used on the server (stateless), so the API scales easily.
 * Author: sandeeprsuthar
 */
@SpringBootApplication
public class EventHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventHubApplication.class, args);
    }
}
