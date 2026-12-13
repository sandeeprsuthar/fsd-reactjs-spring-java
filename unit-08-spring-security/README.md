# Unit 8 – Spring Security

Author: **sandeeprsuthar** · Lab experiment **12**

`secure-course-portal/` is a Spring Boot + Spring Security + MySQL REST API with three roles.

| User | Password | Role | Authorities |
|------|----------|------|-------------|
| admin | Admin@123 | ADMIN | ROLE_ADMIN, course:read, course:write, course:delete, user:read |
| prof.mehta | Faculty@123 | FACULTY | ROLE_FACULTY, course:read, course:write, marks:write |
| sandeep, priya | Student@123 | STUDENT | ROLE_STUDENT, course:read |

| Topic (syllabus) | Where |
|------------------|-------|
| Architecture, filter chain, interceptor pattern | `SecureCoursePortalApplication` (diagram), filter list printed at start-up, `config/AuditFilter` (our own filter) |
| SecurityContext | `controller/PortalController` → `/api/me` (`SecurityContextHolder`, `@AuthenticationPrincipal`) |
| Authentication API | `service/DbUserDetailsService` (users from MySQL), BCrypt `PasswordEncoder`, `AuthenticationManager` in `controller/AuthController` (`/api/auth/login`) |
| Authorization API – URLs | `config/SecurityConfig` → `authorizeHttpRequests` with `permitAll`, `hasRole`, `hasAuthority` |
| Authorities, roles, permissions | `model/Role` (role → permissions) |
| Method-level security | `@EnableMethodSecurity` + `@PreAuthorize` in `MarksController` and `AdminController` |
| 401 vs 403 | custom JSON `AuthenticationEntryPoint` (not logged in) and `AccessDeniedHandler` (no permission) |

Outputs:
- The OUTPUT block at the end of `config/SecurityConfig.java` covers the filter chain, every request made with each user (200/201/204/401/403), the audit log and the `app_users` table with BCrypt hashes.
- `test-output.txt` is the `mvn test` result for `SecurityRulesTest` (6 tests).

## Steps in IntelliJ IDEA
1. Start MySQL and set the user name and password in `application.properties`. The `fsd_security` database is created automatically.
2. *File > Open…* → `secure-course-portal` → **Trust Project**, then set the SDK to 17 or 21.
3. Run `SecureCoursePortalApplication`. The Run window lists the 13 filters of the security filter chain.
4. In **Postman**, open the *Authorization* tab → *Basic Auth* → enter e.g. `sandeep` / `Student@123` and send `GET http://localhost:8080/api/courses`. Try the same with `POST` (body `{"code":"IT603","title":"Cloud"}`) to get **403**, then switch to `prof.mehta` and get **201**.
5. In a browser, http://localhost:8080/api/me shows the browser's login pop-up (HTTP Basic).
6. Right-click `src/test/java` → **Run 'All Tests'**.
