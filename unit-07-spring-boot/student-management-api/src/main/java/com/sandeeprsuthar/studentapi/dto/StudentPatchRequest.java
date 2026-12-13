package com.sandeeprsuthar.studentapi.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;

/**
 * DTO for PATCH: every field is optional; only the fields that are present (not null) are changed.
 * Author: sandeeprsuthar
 */
public record StudentPatchRequest(
        String name,
        @Email(message = "email is not valid") String email,
        @DecimalMin(value = "0.0", message = "cgpa must be 0-10") @DecimalMax(value = "10.0", message = "cgpa must be 0-10") Double cgpa,
        String departmentCode) {
}
