package com.sandeeprsuthar.security.controller;

import com.sandeeprsuthar.security.dto.Requests;
import com.sandeeprsuthar.security.model.Course;
import com.sandeeprsuthar.security.repository.CourseRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Courses. Access is controlled by URL rules in SecurityConfig (no security code in this class):
 *   GET -> course:read (all roles), POST -> course:write (FACULTY, ADMIN), DELETE -> course:delete (ADMIN)
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courses;

    public CourseController(CourseRepository courses) {
        this.courses = courses;
    }

    @GetMapping
    public List<Course> all() {
        return courses.findAll();
    }

    @PostMapping
    public ResponseEntity<Course> create(@Valid @RequestBody Requests.NewCourse r, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courses.save(new Course(r.code(), r.title(), auth.getName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!courses.existsById(id)) return ResponseEntity.notFound().build();
        courses.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
