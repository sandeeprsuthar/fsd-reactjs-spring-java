package com.sandeeprsuthar.security.repository;

import com.sandeeprsuthar.security.model.Mark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Author: sandeeprsuthar */
public interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentOrderByCourseCode(String student);

    Optional<Mark> findByCourseCodeAndStudent(String courseCode, String student);
}
