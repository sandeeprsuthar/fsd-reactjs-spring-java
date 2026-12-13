package com.sandeeprsuthar.studentapi.dto;

import java.time.LocalDateTime;

/**
 * DTO returned to the client. Contains a derived field (grade) and the department as plain text.
 * Author: sandeeprsuthar
 */
public record StudentResponse(Long id, String rollNo, String name, String email, double cgpa, String grade,
                              int admissionYear, String departmentCode, String departmentName, LocalDateTime createdAt) {
}
