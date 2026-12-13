package com.sandeeprsuthar.hibernate.p02_annotations;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * P02 - JPA annotations replace the XML mapping file.
 *   @Entity / @Table            class -> table
 *   @Id / @GeneratedValue       primary key + how it is generated (IDENTITY = MySQL AUTO_INCREMENT)
 *   @Column                     column name, length, nullable, unique, precision/scale
 *   @Enumerated(STRING)         store an enum as text, not as a number
 *   @Transient                  a field that is NOT stored
 *   @Lob                        large text
 *   LocalDate                   mapped to a DATE column automatically
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "employees")
public class Employee {

    public enum Designation { TRAINEE, DEVELOPER, TEAM_LEAD, MANAGER }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "emp_id")
    private Integer id;

    @Column(name = "emp_code", length = 8, nullable = false, unique = true)
    private String code;

    @Column(name = "full_name", length = 60, nullable = false)
    private String name;

    @Column(unique = true, length = 80)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private Designation designation;

    @Column(precision = 10, scale = 2)
    private BigDecimal salary;

    @Column(name = "joined_on")
    private LocalDate joinedOn;

    @Lob
    private String bio;

    @Transient
    private int loginCountThisSession;      // not a column

    protected Employee() {                  // JPA needs a no-arg constructor (can be protected)
    }

    public Employee(String code, String name, String email, Designation designation, BigDecimal salary, LocalDate joinedOn) {
        this.code = code;
        this.name = name;
        this.email = email;
        this.designation = designation;
        this.salary = salary;
        this.joinedOn = joinedOn;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public Designation getDesignation() { return designation; }
    public void setDesignation(Designation designation) { this.designation = designation; }
    public void setBio(String bio) { this.bio = bio; }
    public void setLoginCountThisSession(int n) { this.loginCountThisSession = n; }
    public int getLoginCountThisSession() { return loginCountThisSession; }

    @Override
    public String toString() {
        return String.format("Employee[%d %s %s %s Rs.%s joined %s]", id, code, name, designation, salary, joinedOn);
    }
}
