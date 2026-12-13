package com.sandeeprsuthar.studentapi.config;

import com.sandeeprsuthar.studentapi.dto.StudentRequest;
import com.sandeeprsuthar.studentapi.model.Department;
import com.sandeeprsuthar.studentapi.repository.DepartmentRepository;
import com.sandeeprsuthar.studentapi.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Inserts sample departments and students the first time the application starts (when the tables are empty).
 * Author: sandeeprsuthar
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final DepartmentRepository departments;
    private final StudentService students;

    public DataInitializer(DepartmentRepository departments, StudentService students) {
        this.departments = departments;
        this.students = students;
    }

    @Override
    public void run(String... args) {
        if (departments.count() > 0) return;
        departments.saveAll(List.of(new Department("IT", "Information Technology"),
                new Department("CE", "Computer Engineering"), new Department("EC", "Electronics & Communication")));
        List.of(new StudentRequest("22IT002", "Priya Shah", "priya@ddu.ac.in", 9.10, 2022, "IT"),
                new StudentRequest("22CE003", "Rahul Patel", "rahul@ddu.ac.in", 6.40, 2022, "CE"),
                new StudentRequest("22IT004", "Kavya Joshi", "kavya@ddu.ac.in", 8.05, 2022, "IT"),
                new StudentRequest("22EC005", "Mehul Desai", "mehul@ddu.ac.in", 7.20, 2022, "EC"),
                new StudentRequest("22CE006", "Ananya Rao", "ananya@ddu.ac.in", 9.45, 2022, "CE"),
                new StudentRequest("23IT010", "Dev Trivedi", "dev@ddu.ac.in", 7.85, 2023, "IT")).forEach(students::create);
        log.info("Sample data loaded: {} departments, 6 students", departments.count());
    }
}
