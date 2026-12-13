package com.sandeeprsuthar.studentapi;

import com.sandeeprsuthar.studentapi.dto.StudentRequest;
import com.sandeeprsuthar.studentapi.exception.DuplicateResourceException;
import com.sandeeprsuthar.studentapi.exception.ResourceNotFoundException;
import com.sandeeprsuthar.studentapi.mapper.StudentMapper;
import com.sandeeprsuthar.studentapi.repository.DepartmentRepository;
import com.sandeeprsuthar.studentapi.repository.StudentRepository;
import com.sandeeprsuthar.studentapi.service.StudentServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests of the service layer alone: the repositories are replaced by Mockito mocks (no database, no Spring).
 * Author: sandeeprsuthar
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository students;
    @Mock
    private DepartmentRepository departments;
    @Spy
    private StudentMapper mapper;
    @InjectMocks
    private StudentServiceImpl service;

    private final StudentRequest request = new StudentRequest("22IT001", "Sandeep Suthar", "sandeep@ddu.ac.in", 8.75, 2022, "IT");

    @Test
    @DisplayName("create() refuses a duplicate roll number and never calls save()")
    void duplicateRollNo() {
        when(students.existsByRollNoIgnoreCase("22IT001")).thenReturn(true);
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Roll number 22IT001 already exists");
        verify(students, never()).save(any());
    }

    @Test
    @DisplayName("create() fails with 404-exception when the department does not exist")
    void unknownDepartment() {
        when(departments.findByCodeIgnoreCase("IT")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Department IT not found");
    }

    @Test
    @DisplayName("delete() of a missing id throws ResourceNotFoundException")
    void deleteMissing() {
        when(students.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(ResourceNotFoundException.class);
        verify(students, never()).deleteById(any());
    }
}
