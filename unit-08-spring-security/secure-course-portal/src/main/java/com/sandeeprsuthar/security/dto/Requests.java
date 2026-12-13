package com.sandeeprsuthar.security.dto;

import jakarta.validation.constraints.*;

/**
 * Request bodies used by the controllers (records nested in one file for brevity).
 * Author: sandeeprsuthar
 */
public final class Requests {
    private Requests() {
    }

    public record Register(@NotBlank @Size(min = 3, max = 30) String username,
                           @NotBlank @Size(min = 8) String password,
                           @NotBlank String fullName) {
    }

    public record Login(@NotBlank String username, @NotBlank String password) {
    }

    public record NewCourse(@NotBlank @Pattern(regexp = "[A-Z]{2}\\d{3}") String code, @NotBlank String title) {
    }

    public record MarksEntry(@Min(0) @Max(100) int marks) {
    }
}
