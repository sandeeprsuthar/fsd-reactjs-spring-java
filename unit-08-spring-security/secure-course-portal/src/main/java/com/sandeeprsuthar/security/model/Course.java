package com.sandeeprsuthar.security.model;

import jakarta.persistence.*;

/**
 * A course offered in the portal.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false)
    private String title;

    private String createdBy;

    protected Course() {
    }

    public Course(String code, String title, String createdBy) {
        this.code = code;
        this.title = title;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getCreatedBy() { return createdBy; }
}
