package com.sandeeprsuthar.studentapi.controller;

import com.sandeeprsuthar.studentapi.model.Department;
import com.sandeeprsuthar.studentapi.repository.DepartmentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only list of departments (small enough to return the entity directly).
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository repository;

    public DepartmentController(DepartmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Department> all() {
        return repository.findAll();
    }
}
