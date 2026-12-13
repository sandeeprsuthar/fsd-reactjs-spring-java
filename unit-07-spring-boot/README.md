# Unit 7 – Spring Boot and REST APIs

Author: **sandeeprsuthar** · Lab experiment **11**

| Project | Contents |
|---------|----------|
| `boot-basics/` | `@SpringBootApplication`, auto-configuration, embedded Tomcat, `application.yml`, profiles (dev/prod), `@Value`, `@ConfigurationProperties`, `CommandLineRunner`, `@RestController`, `@PathVariable`, `@RequestParam`, `@RequestHeader`, `@RequestBody`, `ResponseEntity`, JSON request/response, Actuator |
| `student-management-api/` | **Lab 11** – complete REST API with layered architecture, DTOs, mapper, Spring Data JPA, MySQL, validation, global error handling, every HTTP method, Postman collection, JUnit/MockMvc tests |

## Lab 11 – Student Management API

```
controller/   StudentController, DepartmentController   HTTP layer: URLs, status codes, @Valid DTOs
dto/          StudentRequest, StudentPatchRequest, StudentResponse, PageResponse, ErrorResponse, DepartmentStats
mapper/       StudentMapper                             DTO <-> entity conversion
service/      StudentService + StudentServiceImpl       business rules, @Transactional
repository/   StudentRepository, DepartmentRepository   Spring Data JPA (derived queries, @Query, paging)
model/        Student, Department                       @Entity classes (many-to-one)
exception/    GlobalExceptionHandler + 2 exceptions     404 / 409 / 400 as JSON
config/       DataInitializer                           sample data on first start
```

| Method | URL | Result |
|--------|-----|--------|
| GET | `/api/students?department=IT&minCgpa=8&page=0&size=5&sort=cgpa,desc` | 200 page of students |
| GET | `/api/students/{id}` | 200 / 404 |
| GET | `/api/students/roll/{rollNo}` | 200 / 404 |
| GET | `/api/students/search?q=an` | 200 |
| GET | `/api/students/stats` | 200 department statistics |
| POST | `/api/students` | 201 + `Location` / 400 / 404 / 409 |
| PUT | `/api/students/{id}` | 200 / 400 / 404 |
| PATCH | `/api/students/{id}` | 200 / 404 |
| DELETE | `/api/students/{id}` | 204 / 404 |
| GET | `/api/departments` | 200 |

### Outputs
- `controller/StudentController.java` → OUTPUT block with every request and response against MySQL, plus the table contents.
- `postman/Student-Management-API.postman_collection.json` → import into Postman. `postman/newman-run-output.txt` is the result of running the whole collection (15 requests, 21 assertions, 0 failed).
- `test-output.txt` → `mvn test` (10 tests: MockMvc integration tests on H2 and Mockito unit tests).
- `boot-basics`: OUTPUT blocks in `BootBasicsApplication.java` (profiles, configuration) and `HelloController.java` (requests).

## Steps in IntelliJ IDEA
1. Start MySQL. In `src/main/resources/application.properties` set `spring.datasource.username` / `password` (the `fsd_boot` database is created automatically).
2. *File > Open…* → select `student-management-api` (the folder with `pom.xml`) → **Trust Project**, then wait for Maven to download.
3. *File > Project Structure > SDK* → JDK 17 or 21.
4. Open `StudentApiApplication.java` and click ▶ next to `main`. The Run window shows `Tomcat started on port 8080`.
5. Test with **Postman**: *Import* → choose `postman/Student-Management-API.postman_collection.json` → open the collection → **Run**. Or send single requests, e.g. `GET http://localhost:8080/api/students`. For POST/PUT/PATCH choose *Body > raw > JSON*.
6. Run the tests: right-click `src/test/java` → **Run 'All Tests'**, or run `mvn test`. They use H2, so MySQL is not needed.
7. `boot-basics`: open the folder the same way and run `BootBasicsApplication` (port 8081). To try the prod profile: *Run > Edit Configurations > Active profiles* = `prod`.

**New project from scratch:** use https://start.spring.io (or *File > New > Project > Spring Boot* in IntelliJ Ultimate). Choose Maven, Java 17, Spring Boot 3.5.x and the dependencies *Spring Web, Spring Data JPA, Validation, MySQL Driver*, then click **Generate** and open the zip in IntelliJ.
