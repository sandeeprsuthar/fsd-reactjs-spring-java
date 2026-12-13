# Unit 9 (extra) – Capstone: Campus Event Hub

Author: **sandeeprsuthar**

A complete full stack application that uses everything from units 2–8. Students browse college events, sign up or log in, book and cancel seats, and see their own bookings. The admin creates and deletes events and views attendee lists.

```
event-hub-frontend (React 19, Vite, Redux Toolkit, React Router, axios)
        │  JSON over HTTP, header "Authorization: Bearer <JWT>"
        ▼
event-hub-backend (Spring Boot 3.5, Spring Security + JWT, Spring Data JPA, validation)
        │  JPA / Hibernate
        ▼
MySQL database fsd_capstone (users, events, registrations)
```

| Layer | Files |
|-------|-------|
| Back end: model | `AppUser`, `Event`, `Registration` (one-to-many, unique seat per user) |
| Back end: security | `SecurityConfig` (stateless, JWT decoder/encoder HS256, CORS, role from token), `TokenService`, `AuthService` |
| Back end: API | `AuthController` (`/api/auth/login`, `/register`), `EventController` (events, booking, attendees) with `@PreAuthorize` |
| Front end: state | `store/authSlice.js` (login/signup thunks, token in localStorage), `store/eventsSlice.js` (load, book, cancel, create, delete) |
| Front end: HTTP | `api/client.js` (axios instance, adds the Bearer token, logs out on 401) |
| Front end: pages | `EventsPage`, `LoginPage`, `SignupPage`, `MyEventsPage`, `AdminPage`; `ProtectedRoute` for logged-in or admin pages |

Demo logins: `admin / Admin@123`, `sandeep / Student@123`, `priya / Student@123`, `rahul / Student@123`.

## Outputs
- `event-hub-backend/.../controller/EventController.java` has an OUTPUT block with every API call: login, the decoded JWT payload, booking, a full event (409), a tampered token (401), a student calling an admin action (403), and admin actions.
- `event-hub-backend/test-output.txt` holds the JUnit tests that use real JWTs.
- `event-hub-frontend/src/App.jsx` has an OUTPUT block with the 14-step browser walkthrough. Screenshots are in `event-hub-frontend/screenshots/`.

## How to run

### 1. Back end in IntelliJ IDEA
1. Start MySQL. Check `spring.datasource.username/password` in `event-hub-backend/src/main/resources/application.properties`.
2. *File > Open…* → `event-hub-backend` → **Trust Project**, then set the SDK to 17 or 21.
3. Run `EventHubApplication`. It listens on http://localhost:8080 and adds sample data on first start.
4. Optional check in Postman: `POST http://localhost:8080/api/auth/login` with body `{"username":"sandeep","password":"Student@123"}`. Copy the `token`, then for `POST /api/events/2/registration` choose *Authorization > Bearer Token* and paste it.

### 2. Front end in VS Code
1. Open the `event-hub-frontend` folder.
2. In the terminal, run `npm install` (first time) and then `npm run dev`.
3. Open http://localhost:5173. The Vite proxy forwards `/api/*` to port 8080, and the back end also allows this origin through CORS.
4. For a production build, run `npm run build` and then `npm run preview` (http://localhost:4173).

### Ideas to extend
Event images, QR-code tickets, e-mail confirmations (JavaMail from AJT), pagination, a refresh token, and deployment with Docker.
