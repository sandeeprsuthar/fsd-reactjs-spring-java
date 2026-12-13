package com.sandeeprsuthar.eventhub.controller;

import com.sandeeprsuthar.eventhub.dto.Dtos.*;
import com.sandeeprsuthar.eventhub.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Event endpoints used by the React app.
 *   GET    /api/events                    public (registeredByMe is filled when a token is sent)
 *   GET    /api/events/{id}               public
 *   POST   /api/events                    ADMIN
 *   DELETE /api/events/{id}               ADMIN
 *   POST   /api/events/{id}/registration  STUDENT  book a seat
 *   DELETE /api/events/{id}/registration  STUDENT  cancel
 *   GET    /api/events/{id}/attendees     ADMIN
 *   GET    /api/my/registrations          logged-in user
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping("/events")
    public List<EventResponse> all(Authentication auth) {
        return service.all(auth == null ? null : auth.getName());
    }

    @GetMapping("/events/{id}")
    public EventResponse one(@PathVariable Long id, Authentication auth) {
        return service.one(id, auth == null ? null : auth.getName());
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public EventResponse create(@Valid @RequestBody EventRequest r) {
        return service.create(r);
    }

    @DeleteMapping("/events/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/events/{id}/registration")
    @PreAuthorize("hasRole('STUDENT')")
    public EventResponse register(@PathVariable Long id, Authentication auth) {
        return service.register(id, auth.getName());
    }

    @DeleteMapping("/events/{id}/registration")
    @PreAuthorize("hasRole('STUDENT')")
    public EventResponse cancel(@PathVariable Long id, Authentication auth) {
        return service.cancel(id, auth.getName());
    }

    @GetMapping("/events/{id}/attendees")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AttendeeResponse> attendees(@PathVariable Long id) {
        return service.attendees(id);
    }

    @GetMapping("/my/registrations")
    public List<RegistrationResponse> mine(Authentication auth) {
        return service.mine(auth.getName());
    }
}

/*
=================================== OUTPUT ===================================
Run: EventHubApplication (IntelliJ) or mvn spring-boot:run, with MySQL running. Base URL http://localhost:8080
--------------------------------------------------------------------------------
Application console:
  Starting EventHubApplication v1.0.0 using Java 21.0.13.1
  No active profile set, falling back to 1 default profile: "default"
  Tomcat initialized with port 8080 (http)
  Tomcat started on port 8080 (http) with context path '/'
  Started EventHubApplication in 7.137 seconds (process running for 7.95)
  Sample data loaded: 4 users, 4 events, 3 registrations
  sandeep registered for #2 Spring Boot + React Workshop
  Event created: #5 Git & GitHub Bootcamp

Requests:

### 1. Public list of events (no token)
> GET /api/events
< 200 application/json
  [
    {
      "id": 2,
      "title": "Spring Boot + React Workshop",
      "description": "Hands-on: REST API with Spring Boot, front end with React and JWT login.",
      "category": "WORKSHOP",
      "venue": "Lab C-204",
      "startsAt": "2027-01-09T10:00:00",
      "seats": 3,
      "registered": 2,
      "seatsLeft": 1,
      "registeredByMe": false
    },
    {
      "id": 3,
      "title": "AI in Healthcare - Guest Seminar",
      "description": "Talk by an industry expert on ML models used in hospitals.",
      "category": "SEMINAR",
      "venue": "Main Auditorium",
      "startsAt": "2027-01-15T14:30:00",
      "seats": 200,
      "registered": 0,
      "seatsLeft": 200,
      "registeredByMe": false
    },
    {
      "id": 1,
      "title": "Code Sprint 24h Hackathon",
      "description": "Build a full stack app in 24 hours. Teams of 2-4. Prizes worth Rs. 50,000.",
      "category": "HACKATHON",
      "venue": "IT Seminar Hall",
      "startsAt": "2027-01-22T09:00:00",
      "seats": 60,
      "registered": 1,
      "seatsLeft": 59,
      "registeredByMe": false
    },
    {
      "id": 4,
      "title": "Tech Fest 2027 - Robo Race",
      "description": "Line-follower and maze robots compete for the trophy.",
      "category": "FEST",
      "venue": "Sports Ground",
      "startsAt": "2027-02-12T11:00:00",
      "seats": 40,
      "registered": 0,
      "seatsLeft": 40,
      "registeredByMe": false
    }
  ]

### 2. Book without a token -> 401 (WWW-Authenticate: Bearer)
> POST /api/events/2/registration
< 401   WWW-Authenticate: Bearer

### 3. Login -> JWT
> POST /api/auth/login
  request body: {"username": "sandeep", "password": "wrong"}
< 401 application/json
  {
    "status": 401,
    "message": "Wrong username or password"
  }

> POST /api/auth/login
  request body: {"username": "sandeep", "password": "Student@123"}
< 200 application/json
  {
    "token": "eyJhbGciOiJIU...(JWT shortened)",
    "tokenType": "Bearer",
    "expiresInSeconds": 3600,
    "username": "sandeep",
    "fullName": "Sandeep Suthar",
    "role": "STUDENT"
  }

  The token has 3 parts (header.payload.signature). Decoded payload (anyone can read it, nobody can change it):
  {"iss": "ddu-event-hub", "sub": "sandeep", "role": "STUDENT", "name": "Sandeep Suthar"}  + iat/exp timestamps (60 minutes)

### 4. Book the last seat of event 2 with the token, then try again (409)
> POST /api/events/2/registration   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
< 200 application/json
  {
    "id": 2,
    "title": "Spring Boot + React Workshop",
    "description": "Hands-on: REST API with Spring Boot, front end with React and JWT login.",
    "category": "WORKSHOP",
    "venue": "Lab C-204",
    "startsAt": "2027-01-09T10:00:00",
    "seats": 3,
    "registered": 3,
    "seatsLeft": 0,
    "registeredByMe": true
  }

> POST /api/events/2/registration   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
< 409 application/json
  {
    "status": 409,
    "message": "You are already registered for Spring Boot + React Workshop"
  }

### 5. A new student signs up and finds the workshop full (409)
> POST /api/auth/register
  request body: {"username": "Kavya!", "password": "short", "fullName": "", "branch": "XX"}
< 400 application/json
  {
    "status": 400,
    "message": "Please correct the highlighted fields",
    "fieldErrors": {
      "branch": "must match \"IT|CE|EC|ME\"",
      "fullName": "must not be blank",
      "password": "password needs at least 8 characters",
      "username": "use lower-case letters, digits, . or _"
    }
  }

> POST /api/auth/register
  request body: {"username": "kavya", "password": "Kavya@2026", "fullName": "Kavya Joshi", "branch": "IT"}
< 201 application/json
  {
    "token": "eyJhbGciOiJIU...(JWT shortened)",
    "tokenType": "Bearer",
    "expiresInSeconds": 3600,
    "username": "kavya",
    "fullName": "Kavya Joshi",
    "role": "STUDENT"
  }

> POST /api/events/2/registration   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
< 409 application/json
  {
    "status": 409,
    "message": "Spring Boot + React Workshop is full"
  }

### 6. Tampered token -> 401; student tries an admin action -> 403
> GET /api/my/registrations   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
< 401 

> POST /api/events   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
  request body: {"title": "x", "category": "FEST", "venue": "y", "startsAt": "2027-03-01T10:00:00", "seats": 5}
< 403 

### 7. Admin creates an event and views attendees
> POST /api/auth/login
  request body: {"username": "admin", "password": "Admin@123"}
< 200 application/json
  {
    "token": "eyJhbGciOiJIU...(JWT shortened)",
    "tokenType": "Bearer",
    "expiresInSeconds": 3600,
    "username": "admin",
    "fullName": "Event Coordinator",
    "role": "ADMIN"
  }

> POST /api/events   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
  request body: {"title": "Git & GitHub Bootcamp", "description": "Branches, pull requests and GitHub Actions.", "category": "WORKSHOP", "venue": "Lab C-101", "startsAt": "2027-01-30T10:00:00", "seats": 50}
< 201 application/json
  {
    "id": 5,
    "title": "Git & GitHub Bootcamp",
    "description": "Branches, pull requests and GitHub Actions.",
    "category": "WORKSHOP",
    "venue": "Lab C-101",
    "startsAt": "2027-01-30T10:00:00",
    "seats": 50,
    "registered": 0,
    "seatsLeft": 50,
    "registeredByMe": false
  }

> GET /api/events/2/attendees   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
< 200 application/json
  [
    {
      "username": "priya",
      "fullName": "Priya Shah",
      "branch": "IT",
      "registeredAt": "2026-12-13T18:01:19"
    },
    {
      "username": "rahul",
      "fullName": "Rahul Patel",
      "branch": "CE",
      "registeredAt": "2026-12-13T18:01:19"
    },
    {
      "username": "sandeep",
      "fullName": "Sandeep Suthar",
      "branch": "IT",
      "registeredAt": "2026-12-13T18:01:21"
    }
  ]

### 8. My registrations
> GET /api/my/registrations   Authorization: Bearer eyJhbGciOiJIU...(JWT shortened)
< 200 application/json
  [
    {
      "eventId": 2,
      "eventTitle": "Spring Boot + React Workshop",
      "startsAt": "2027-01-09T10:00:00",
      "venue": "Lab C-204",
      "registeredAt": "2026-12-13T18:01:21"
    }
  ]

*/
