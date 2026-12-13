package com.sandeeprsuthar.hibernate.p01_xml_config;

/**
 * P01 - A plain Java class (POJO) with no annotations. Its mapping to the table is in Student.hbm.xml.
 * Hibernate needs: a no-argument constructor, an identifier property, getters and setters.
 * Author: sandeeprsuthar
 */
public class Student {
    private Long id;
    private String enrollmentNo;
    private String name;
    private String branch;
    private double cgpa;

    public Student() {
    }

    public Student(String enrollmentNo, String name, String branch, double cgpa) {
        this.enrollmentNo = enrollmentNo;
        this.name = name;
        this.branch = branch;
        this.cgpa = cgpa;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    @Override
    public String toString() {
        return String.format("Student[id=%d, %s, %s, %s, cgpa=%.2f]", id, enrollmentNo, name, branch, cgpa);
    }
}
