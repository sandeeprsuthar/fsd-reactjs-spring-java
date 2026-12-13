package com.sandeeprsuthar.thymeleaf.model;

import com.sandeeprsuthar.thymeleaf.validation.PasswordsMatch;
import com.sandeeprsuthar.thymeleaf.validation.RollNumber;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Lab 10 - Form-backing bean with Bean Validation (jakarta.validation) annotations.
 * Messages in {braces} are keys in messages.properties.
 * Author: sandeeprsuthar
 */
@PasswordsMatch
public class InternshipApplication {

    @NotBlank(message = "{name.required}")
    @Pattern(regexp = "^$|.{3,50}", message = "{name.size}")          // "^$|" = skip this check when empty (@NotBlank reports it)
    private String fullName;

    @NotBlank(message = "{rollNo.required}")
    @RollNumber
    private String rollNo;

    @NotBlank(message = "{email.required}")
    @Email(message = "{email.invalid}")
    @Pattern(regexp = "^$|.+@ddu\\.ac\\.in$", message = "{email.college}")
    private String email;

    @NotBlank(message = "{mobile.required}")
    @Pattern(regexp = "^$|[6-9]\\d{9}", message = "{mobile.invalid}")
    private String mobile;

    @NotNull(message = "{cgpa.required}")
    @DecimalMin(value = "6.0", message = "{cgpa.min}")
    @DecimalMax(value = "10.0", message = "{cgpa.max}")
    private Double cgpa;

    @NotNull(message = "{dob.required}")
    @Past(message = "{dob.past}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @NotNull(message = "{start.required}")
    @Future(message = "{start.future}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotBlank(message = "{domain.required}")
    private String domain;

    @Min(value = 2, message = "{duration.range}")
    @Max(value = 6, message = "{duration.range}")
    private int durationMonths = 2;

    @NotBlank(message = "{password.required}")
    @Pattern(regexp = "^$|.{8,}", message = "{password.size}")
    @Pattern(regexp = "^$|^(?=.*[A-Z])(?=.*\\d).*$", message = "{password.strength}")
    private String password;

    private String confirmPassword;

    @AssertTrue(message = "{terms.required}")
    private boolean acceptTerms;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public boolean isAcceptTerms() { return acceptTerms; }
    public void setAcceptTerms(boolean acceptTerms) { this.acceptTerms = acceptTerms; }
}
