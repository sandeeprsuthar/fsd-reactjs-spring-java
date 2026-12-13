package com.sandeeprsuthar.thymeleaf.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom field constraint: a DDU roll number like 22IT001 (2-digit year, branch code IT/CE/EC/ME, 3 digits),
 * and the admission year must be between 2019 and 2026.
 * Author: sandeeprsuthar
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RollNumberValidator.class)
public @interface RollNumber {
    String message() default "{rollNo.invalid}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
