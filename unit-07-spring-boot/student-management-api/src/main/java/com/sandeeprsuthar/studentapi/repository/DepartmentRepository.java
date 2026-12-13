package com.sandeeprsuthar.studentapi.repository;

import com.sandeeprsuthar.studentapi.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository layer: Spring Data JPA writes the implementation at start-up.
 * Author: sandeeprsuthar
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByCodeIgnoreCase(String code);
}
