package com.sandeeprsuthar.security.repository;

import com.sandeeprsuthar.security.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Author: sandeeprsuthar */
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCode(String code);
}
