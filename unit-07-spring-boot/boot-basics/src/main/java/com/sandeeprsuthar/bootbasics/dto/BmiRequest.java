package com.sandeeprsuthar.bootbasics.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

/**
 * P02 - JSON request body. Jackson converts {"name":"Sandeep","heightCm":172,"weightKg":68} into this record.
 * Author: sandeeprsuthar
 */
public record BmiRequest(
        @NotBlank String name,
        @DecimalMin("50") @DecimalMax("250") double heightCm,
        @DecimalMin("10") @DecimalMax("300") double weightKg) {
}
