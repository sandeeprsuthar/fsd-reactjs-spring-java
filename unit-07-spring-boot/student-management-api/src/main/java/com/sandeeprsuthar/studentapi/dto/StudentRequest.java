package com.sandeeprsuthar.studentapi.dto;

import jakarta.validation.constraints.*;

/**
 * DTO for POST and PUT: the JSON a client sends. Validation happens here, before the service is called.
 * Author: sandeeprsuthar
 */
public record StudentRequest(
        @NotBlank(message = "rollNo is required")
        @Pattern(regexp = "\\d{2}(IT|CE|EC)\\d{3}", message = "rollNo must look like 22IT001")
        String rollNo,

        @NotBlank(message = "name is required")
        @Size(min = 3, max = 60, message = "name must be 3-60 characters")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email is not valid")
        String email,

        @DecimalMin(value = "0.0", message = "cgpa must be 0-10")
        @DecimalMax(value = "10.0", message = "cgpa must be 0-10")
        double cgpa,

        @Min(value = 2019, message = "admissionYear must be 2019-2026")
        @Max(value = 2026, message = "admissionYear must be 2019-2026")
        int admissionYear,

        @NotBlank(message = "departmentCode is required")
        String departmentCode) {
}
