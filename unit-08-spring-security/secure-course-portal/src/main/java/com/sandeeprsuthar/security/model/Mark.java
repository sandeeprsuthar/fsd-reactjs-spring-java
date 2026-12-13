package com.sandeeprsuthar.security.model;

import jakarta.persistence.*;

/**
 * Marks of one student in one course.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(columnNames = {"course_code", "student"}))
public class Mark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false)
    private String courseCode;

    @Column(nullable = false)
    private String student;

    private int marks;

    private String enteredBy;

    protected Mark() {
    }

    public Mark(String courseCode, String student, int marks, String enteredBy) {
        this.courseCode = courseCode;
        this.student = student;
        this.marks = marks;
        this.enteredBy = enteredBy;
    }

    public String getCourseCode() { return courseCode; }
    public String getStudent() { return student; }
    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }
    public String getEnteredBy() { return enteredBy; }
    public void setEnteredBy(String enteredBy) { this.enteredBy = enteredBy; }
}
