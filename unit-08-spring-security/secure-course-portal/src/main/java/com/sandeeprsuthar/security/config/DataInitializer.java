package com.sandeeprsuthar.security.config;

import com.sandeeprsuthar.security.model.AppUser;
import com.sandeeprsuthar.security.model.Course;
import com.sandeeprsuthar.security.model.Mark;
import com.sandeeprsuthar.security.model.Role;
import com.sandeeprsuthar.security.repository.AppUserRepository;
import com.sandeeprsuthar.security.repository.CourseRepository;
import com.sandeeprsuthar.security.repository.MarkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sample users (passwords are stored as BCrypt hashes), courses and marks - inserted only when the tables are empty.
 *   admin / Admin@123        prof.mehta / Faculty@123        sandeep / Student@123        priya / Student@123
 * Author: sandeeprsuthar
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppUserRepository users;
    private final CourseRepository courses;
    private final MarkRepository marks;
    private final PasswordEncoder encoder;

    public DataInitializer(AppUserRepository users, CourseRepository courses, MarkRepository marks, PasswordEncoder encoder) {
        this.users = users;
        this.courses = courses;
        this.marks = marks;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        users.saveAll(List.of(
                new AppUser("admin", encoder.encode("Admin@123"), "Portal Administrator", Role.ADMIN),
                new AppUser("prof.mehta", encoder.encode("Faculty@123"), "Prof. R. Mehta", Role.FACULTY),
                new AppUser("sandeep", encoder.encode("Student@123"), "Sandeep Suthar", Role.STUDENT),
                new AppUser("priya", encoder.encode("Student@123"), "Priya Shah", Role.STUDENT)));
        courses.saveAll(List.of(new Course("IT601", "Full Stack Development", "prof.mehta"),
                new Course("IT602", "Machine Learning", "prof.mehta")));
        marks.saveAll(List.of(new Mark("IT601", "sandeep", 86, "prof.mehta"), new Mark("IT602", "sandeep", 78, "prof.mehta"),
                new Mark("IT601", "priya", 91, "prof.mehta")));
        log.info("Sample data: 4 users, 2 courses, 3 marks. Stored hash of sandeep's password: {}...",
                users.findByUsername("sandeep").orElseThrow().getPassword().substring(0, 7));
    }
}
