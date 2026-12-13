package com.sandeeprsuthar.bootbasics.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

/**
 * P02 - JSON response. Every getter / record component becomes a JSON field.
 * @JsonProperty renames a field in the JSON output.
 * Author: sandeeprsuthar
 */
public record BmiResponse(String name, double bmi, String category, @JsonProperty("checked_on") LocalDate checkedOn, String tip) {
}
