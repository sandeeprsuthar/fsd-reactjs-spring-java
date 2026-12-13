package com.sandeeprsuthar.thymeleaf.validation;

import com.sandeeprsuthar.thymeleaf.model.InternshipApplication;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom CLASS-level constraint: compares two fields (password and confirmPassword).
 * The error is attached to the confirmPassword field so it shows next to that input.
 * Author: sandeeprsuthar
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordsMatch.Validator.class)
public @interface PasswordsMatch {
    String message() default "{password.mismatch}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<PasswordsMatch, InternshipApplication> {
        @Override
        public boolean isValid(InternshipApplication app, ConstraintValidatorContext ctx) {
            if (app.getPassword() == null || app.getPassword().equals(app.getConfirmPassword())) return true;
            ctx.disableDefaultConstraintViolation();
            ctx.buildConstraintViolationWithTemplate(ctx.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("confirmPassword").addConstraintViolation();
            return false;
        }
    }
}
