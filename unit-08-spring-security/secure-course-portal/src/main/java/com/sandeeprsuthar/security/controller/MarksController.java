package com.sandeeprsuthar.security.controller;

import com.sandeeprsuthar.security.dto.Requests;
import com.sandeeprsuthar.security.model.Mark;
import com.sandeeprsuthar.security.repository.MarkRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Method-level security with @PreAuthorize (SpEL expressions evaluated BEFORE the method runs):
 *   a student may read ONLY his/her own marks; faculty and admin may read anyone's
 *   only users with the marks:write authority (faculty) may enter marks
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/marks")
public class MarksController {

    private final MarkRepository marks;

    public MarksController(MarkRepository marks) {
        this.marks = marks;
    }

    @GetMapping("/{username}")
    @PreAuthorize("#username == authentication.name or hasAnyRole('FACULTY', 'ADMIN')")
    public List<Mark> marksOf(@PathVariable String username) {
        return marks.findByStudentOrderByCourseCode(username);
    }

    @PutMapping("/{courseCode}/{username}")
    @PreAuthorize("hasAuthority('marks:write')")
    public Mark enter(@PathVariable String courseCode, @PathVariable String username, @Valid @RequestBody Requests.MarksEntry r,
                      Authentication auth) {
        Mark m = marks.findByCourseCodeAndStudent(courseCode, username).orElseGet(() -> new Mark(courseCode, username, 0, auth.getName()));
        m.setMarks(r.marks());
        m.setEnteredBy(auth.getName());
        return marks.save(m);
    }
}
