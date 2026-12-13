package com.sandeeprsuthar.studentapi.controller;

import com.sandeeprsuthar.studentapi.dto.*;
import com.sandeeprsuthar.studentapi.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Lab 11 - REST controller with every HTTP method.
 *
 *   GET    /api/students                  list (filter ?department=IT&minCgpa=8, paging ?page=0&size=5&sort=cgpa,desc)  200
 *   GET    /api/students/{id}             one student                                                                   200 / 404
 *   GET    /api/students/roll/{rollNo}    by roll number                                                                200 / 404
 *   GET    /api/students/search?q=        name contains text                                                            200
 *   GET    /api/students/stats            department-wise statistics (JPQL projection)                                  200
 *   POST   /api/students                  create  -> 201 Created + Location header                                      201 / 400 / 404 / 409
 *   PUT    /api/students/{id}             replace the whole student                                                     200 / 400 / 404
 *   PATCH  /api/students/{id}             change only the fields sent                                                   200 / 404
 *   DELETE /api/students/{id}             remove                                                                        204 / 404
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "http://localhost:5173")              // allow the React dev server to call this API
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<StudentResponse> list(@RequestParam(required = false) String department,
                                              @RequestParam(defaultValue = "0") double minCgpa,
                                              @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.findAll(department, minCgpa, pageable);
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/roll/{rollNo}")
    public StudentResponse byRollNo(@PathVariable String rollNo) {
        return service.findByRollNo(rollNo);
    }

    @GetMapping("/search")
    public List<StudentResponse> search(@RequestParam("q") String text) {
        return service.search(text);
    }

    @GetMapping("/stats")
    public List<DepartmentStats> stats() {
        return service.stats();
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public StudentResponse replace(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public StudentResponse patch(@PathVariable Long id, @Valid @RequestBody StudentPatchRequest request) {
        return service.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

/*
=================================== OUTPUT ===================================
Run: StudentApiApplication (IntelliJ) or mvn spring-boot:run, with MySQL running. Base URL http://localhost:8080
'>' = request, '<' = response status/headers, then the JSON body
--------------------------------------------------------------------------------
Application console:
  Starting StudentApiApplication v1.0.0 using Java 21.0.13.1
  No active profile set, falling back to 1 default profile: "default"
  Tomcat initialized with port 8080 (http)
  Tomcat started on port 8080 (http) with context path '/'
  Started StudentApiApplication in 4.782 seconds (process running for 5.398)
  Created student Priya Shah (22IT002) with id 1
  Created student Rahul Patel (22CE003) with id 2
  Created student Kavya Joshi (22IT004) with id 3
  Created student Mehul Desai (22EC005) with id 4
  Created student Ananya Rao (22CE006) with id 5
  Created student Dev Trivedi (23IT010) with id 6
  Sample data loaded: 3 departments, 6 students
  Created student Sandeep Suthar (22IT001) with id 7
  Replaced student id 7
  Patched student id 7
  Deleted student id 7
  Commencing graceful shutdown. Waiting for active requests to complete
  Graceful shutdown complete

Requests (as sent from Postman):

> GET /api/students
< 200 application/json
  {
    "content": [
      {
        "id": 1,
        "rollNo": "22IT002",
        "name": "Priya Shah",
        "email": "priya@ddu.ac.in",
        "cgpa": 9.1,
        "grade": "O",
        "admissionYear": 2022,
        "departmentCode": "IT",
        "departmentName": "Information Technology",
        "createdAt": "2026-12-13T13:53:04"
      },
      {
        "id": 2,
        "rollNo": "22CE003",
        "name": "Rahul Patel",
        "email": "rahul@ddu.ac.in",
        "cgpa": 6.4,
        "grade": "B",
        "admissionYear": 2022,
        "departmentCode": "CE",
        "departmentName": "Computer Engineering",
        "createdAt": "2026-12-13T13:53:04"
      },
      {
        "id": 3,
        "rollNo": "22IT004",
        "name": "Kavya Joshi",
        "email": "kavya@ddu.ac.in",
        "cgpa": 8.05,
        "grade": "A+",
        "admissionYear": 2022,
        "departmentCode": "IT",
        "departmentName": "Information Technology",
        "createdAt": "2026-12-13T13:53:04"
      },
      {
        "id": 4,
        "rollNo": "22EC005",
        "name": "Mehul Desai",
        "email": "mehul@ddu.ac.in",
        "cgpa": 7.2,
        "grade": "A",
        "admissionYear": 2022,
        "departmentCode": "EC",
        "departmentName": "Electronics & Communication",
        "createdAt": "2026-12-13T13:53:04"
      },
      {
        "id": 5,
        "rollNo": "22CE006",
        "name": "Ananya Rao",
        "email": "ananya@ddu.ac.in",
        "cgpa": 9.45,
        "grade": "O",
        "admissionYear": 2022,
        "departmentCode": "CE",
        "departmentName": "Computer Engineering",

> GET /api/students?department=IT&minCgpa=8&sort=cgpa,desc
< 200 application/json
  {
    "content": [
      {
        "id": 1,
        "rollNo": "22IT002",
        "name": "Priya Shah",
        "email": "priya@ddu.ac.in",
        "cgpa": 9.1,
        "grade": "O",
        "admissionYear": 2022,
        "departmentCode": "IT",
        "departmentName": "Information Technology",
        "createdAt": "2026-12-13T13:53:04"
      },
      {
        "id": 3,
        "rollNo": "22IT004",
        "name": "Kavya Joshi",
        "email": "kavya@ddu.ac.in",
        "cgpa": 8.05,
        "grade": "A+",
        "admissionYear": 2022,
        "departmentCode": "IT",
        "departmentName": "Information Technology",
        "createdAt": "2026-12-13T13:53:04"
      }
    ],
    "page": 0,
    "size": 5,
    "totalElements": 2,
    "totalPages": 1,
    "last": true
  }

> POST /api/students
  request body: {"rollNo": "22IT001", "name": "Sandeep Suthar", "email": "Sandeep@DDU.ac.in", "cgpa": 8.75, "admissionYear": 2022, "departmentCode": "IT"}
< 201 application/json  Location: http://localhost:8080/api/students/7
  {
    "id": 7,
    "rollNo": "22IT001",
    "name": "Sandeep Suthar",
    "email": "sandeep@ddu.ac.in",
    "cgpa": 8.75,
    "grade": "A+",
    "admissionYear": 2022,
    "departmentCode": "IT",
    "departmentName": "Information Technology",
    "createdAt": "2026-12-13T13:53:06.737301"
  }

> POST /api/students
  request body: {"rollNo": "22IT001", "name": "Sandeep Suthar", "email": "Sandeep@DDU.ac.in", "cgpa": 8.75, "admissionYear": 2022, "departmentCode": "IT"}
< 409 application/json
  {
    "timestamp": "2026-12-13T13:53:06",
    "status": 409,
    "error": "Conflict",
    "message": "Roll number 22IT001 already exists",
    "path": "/api/students"
  }

> POST /api/students
  request body: {"rollNo": "IT1", "name": "S", "email": "not-an-email", "cgpa": 12, "admissionYear": 2015, "departmentCode": ""}
< 400 application/json
  {
    "timestamp": "2026-12-13T13:53:06",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed for 6 field(s)",
    "path": "/api/students",
    "fieldErrors": {
      "admissionYear": "admissionYear must be 2019-2026",
      "cgpa": "cgpa must be 0-10",
      "departmentCode": "departmentCode is required",
      "email": "email is not valid",
      "name": "name must be 3-60 characters",
      "rollNo": "rollNo must look like 22IT001"
    }
  }

> POST /api/students
  request body: {"rollNo": "22IT099", "name": "Sandeep Suthar", "email": "x@ddu.ac.in", "cgpa": 8.75, "admissionYear": 2022, "departmentCode": "ME"}
< 404 application/json
  {
    "timestamp": "2026-12-13T13:53:06",
    "status": 404,
    "error": "Not Found",
    "message": "Department ME not found",
    "path": "/api/students"
  }

> GET /api/students/7
< 200 application/json
  {
    "id": 7,
    "rollNo": "22IT001",
    "name": "Sandeep Suthar",
    "email": "sandeep@ddu.ac.in",
    "cgpa": 8.75,
    "grade": "A+",
    "admissionYear": 2022,
    "departmentCode": "IT",
    "departmentName": "Information Technology",
    "createdAt": "2026-12-13T13:53:06"
  }

> GET /api/students/roll/22it001
< 200 application/json
  {
    "id": 7,
    "rollNo": "22IT001",
    "name": "Sandeep Suthar",
    "email": "sandeep@ddu.ac.in",
    "cgpa": 8.75,
    "grade": "A+",
    "admissionYear": 2022,
    "departmentCode": "IT",
    "departmentName": "Information Technology",
    "createdAt": "2026-12-13T13:53:06"
  }

> GET /api/students/search?q=an
< 200 application/json
  [
    {
      "id": 5,
      "rollNo": "22CE006",
      "name": "Ananya Rao",
      "email": "ananya@ddu.ac.in",
      "cgpa": 9.45,
      "grade": "O",
      "admissionYear": 2022,
      "departmentCode": "CE",
      "departmentName": "Computer Engineering",
      "createdAt": "2026-12-13T13:53:04"
    },
    {
      "id": 7,
      "rollNo": "22IT001",
      "name": "Sandeep Suthar",
      "email": "sandeep@ddu.ac.in",
      "cgpa": 8.75,
      "grade": "A+",
      "admissionYear": 2022,
      "departmentCode": "IT",
      "departmentName": "Information Technology",
      "createdAt": "2026-12-13T13:53:06"
    }
  ]

> PUT /api/students/7
  request body: {"rollNo": "22IT001", "name": "Sandeep R. Suthar", "email": "sandeep.suthar@ddu.ac.in", "cgpa": 8.9, "admissionYear": 2022, "departmentCode": "CE"}
< 200 application/json
  {
    "id": 7,
    "rollNo": "22IT001",
    "name": "Sandeep R. Suthar",
    "email": "sandeep.suthar@ddu.ac.in",
    "cgpa": 8.9,
    "grade": "A+",
    "admissionYear": 2022,
    "departmentCode": "CE",
    "departmentName": "Computer Engineering",
    "createdAt": "2026-12-13T13:53:06"
  }

> PATCH /api/students/7
  request body: {"cgpa": 9.3}
< 200 application/json
  {
    "id": 7,
    "rollNo": "22IT001",
    "name": "Sandeep R. Suthar",
    "email": "sandeep.suthar@ddu.ac.in",
    "cgpa": 9.3,
    "grade": "O",
    "admissionYear": 2022,
    "departmentCode": "CE",
    "departmentName": "Computer Engineering",
    "createdAt": "2026-12-13T13:53:06"
  }

> GET /api/students/stats
< 200 application/json
  [
    {
      "departmentCode": "CE",
      "students": 3,
      "averageCgpa": 8.38,
      "topCgpa": 9.45
    },
    {
      "departmentCode": "IT",
      "students": 3,
      "averageCgpa": 8.33,
      "topCgpa": 9.1
    },
    {
      "departmentCode": "EC",
      "students": 1,
      "averageCgpa": 7.2,
      "topCgpa": 7.2
    }
  ]

> DELETE /api/students/7
< 204 

> GET /api/students/7
< 404 application/json
  {
    "timestamp": "2026-12-13T13:53:07",
    "status": 404,
    "error": "Not Found",
    "message": "Student with id 7 not found",
    "path": "/api/students/7"
  }

> GET /api/students/abc
< 400 application/json
  {
    "timestamp": "2026-12-13T13:53:07",
    "status": 400,
    "error": "Bad Request",
    "message": "Parameter 'id' has an invalid value: abc",
    "path": "/api/students/abc"
  }

> POST /api/students   Content-Type: application/json
  request body: {bad json
< 400 application/json
  {
    "timestamp": "2026-12-13T13:53:07",
    "status": 400,
    "error": "Bad Request",
    "message": "Request body is missing or is not valid JSON",
    "path": "/api/students"
  }

Table students in MySQL (database fsd_boot) after the run:
  +----+---------+-------------+------+------+
  | id | roll_no | name        | cgpa | dept |
  +----+---------+-------------+------+------+
  |  1 | 22IT002 | Priya Shah  |  9.1 | IT   |
  |  2 | 22CE003 | Rahul Patel |  6.4 | CE   |
  |  3 | 22IT004 | Kavya Joshi | 8.05 | IT   |
  |  4 | 22EC005 | Mehul Desai |  7.2 | EC   |
  |  5 | 22CE006 | Ananya Rao  | 9.45 | CE   |
  |  6 | 23IT010 | Dev Trivedi | 7.85 | IT   |
  +----+---------+-------------+------+------+
*/
