package com.sandeeprsuthar.studentapi.service;

import com.sandeeprsuthar.studentapi.dto.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service layer contract. Controllers depend on this interface, not on the implementation.
 * Author: sandeeprsuthar
 */
public interface StudentService {
    PageResponse<StudentResponse> findAll(String departmentCode, double minCgpa, Pageable pageable);

    StudentResponse findById(Long id);

    StudentResponse findByRollNo(String rollNo);

    List<StudentResponse> search(String text);

    StudentResponse create(StudentRequest request);

    StudentResponse replace(Long id, StudentRequest request);

    StudentResponse patch(Long id, StudentPatchRequest request);

    void delete(Long id);

    List<DepartmentStats> stats();
}
