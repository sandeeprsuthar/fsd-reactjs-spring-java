package com.sandeeprsuthar.thymeleaf.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Logic behind @RollNumber. Returning true for null lets @NotBlank report the "required" error separately.
 * Author: sandeeprsuthar
 */
public class RollNumberValidator implements ConstraintValidator<RollNumber, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;
        if (!value.matches("\\d{2}(IT|CE|EC|ME)\\d{3}")) return false;
        int year = 2000 + Integer.parseInt(value.substring(0, 2));
        return year >= 2019 && year <= 2026;
    }
}
