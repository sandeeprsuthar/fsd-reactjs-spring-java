package com.sandeeprsuthar.studentapi.service;

import com.sandeeprsuthar.studentapi.dto.*;
import com.sandeeprsuthar.studentapi.exception.DuplicateResourceException;
import com.sandeeprsuthar.studentapi.exception.ResourceNotFoundException;
import com.sandeeprsuthar.studentapi.mapper.StudentMapper;
import com.sandeeprsuthar.studentapi.model.Department;
import com.sandeeprsuthar.studentapi.model.Student;
import com.sandeeprsuthar.studentapi.repository.DepartmentRepository;
import com.sandeeprsuthar.studentapi.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer: business rules (unique roll number / email, department must exist) and transactions.
 * @Transactional(readOnly = true) on the class; write methods override it with @Transactional.
 * Author: sandeeprsuthar
 */
@Service
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final StudentMapper mapper;

    public StudentServiceImpl(StudentRepository students, DepartmentRepository departments, StudentMapper mapper) {
        this.students = students;
        this.departments = departments;
        this.mapper = mapper;
    }

    @Override
    public PageResponse<StudentResponse> findAll(String departmentCode, double minCgpa, Pageable pageable) {
        Page<Student> page = departmentCode == null
                ? students.findByCgpaGreaterThanEqual(minCgpa, pageable)
                : students.findByDepartmentCodeIgnoreCaseAndCgpaGreaterThanEqual(departmentCode, minCgpa, pageable);
        return PageResponse.of(page.map(mapper::toResponse));
    }

    @Override
    public StudentResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Override
    public StudentResponse findByRollNo(String rollNo) {
        return students.findByRollNoIgnoreCase(rollNo).map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Student with roll number " + rollNo + " not found"));
    }

    @Override
    public List<StudentResponse> search(String text) {
        return students.findByNameContainingIgnoreCaseOrderByName(text).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public StudentResponse create(StudentRequest r) {
        if (students.existsByRollNoIgnoreCase(r.rollNo())) throw new DuplicateResourceException("Roll number " + r.rollNo() + " already exists");
        if (students.existsByEmailIgnoreCase(r.email())) throw new DuplicateResourceException("Email " + r.email() + " already exists");
        Student saved = students.save(mapper.toEntity(r, department(r.departmentCode())));
        log.info("Created student {} ({}) with id {}", saved.getName(), saved.getRollNo(), saved.getId());
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse replace(Long id, StudentRequest r) {
        Student s = getOrThrow(id);
        mapper.copy(r, s, department(r.departmentCode()));
        log.info("Replaced student id {}", id);
        return mapper.toResponse(students.saveAndFlush(s));
    }

    @Override
    @Transactional
    public StudentResponse patch(Long id, StudentPatchRequest r) {
        Student s = getOrThrow(id);
        mapper.patch(r, s, r.departmentCode() == null ? null : department(r.departmentCode()));
        log.info("Patched student id {}", id);
        return mapper.toResponse(students.saveAndFlush(s));          // dirty checking would also save it at commit
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!students.existsById(id)) throw new ResourceNotFoundException("Student with id " + id + " not found");
        students.deleteById(id);
        log.info("Deleted student id {}", id);
    }

    @Override
    public List<DepartmentStats> stats() {
        return students.departmentStats().stream()
                .map(d -> new DepartmentStats(d.departmentCode(), d.students(), Math.round(d.averageCgpa() * 100) / 100.0, d.topCgpa()))
                .toList();
    }

    private Student getOrThrow(Long id) {
        return students.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student with id " + id + " not found"));
    }

    private Department department(String code) {
        return departments.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ResourceNotFoundException("Department " + code + " not found"));
    }
}
