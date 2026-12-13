package com.sandeeprsuthar.mvc.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Form-backing object: Spring copies request parameters into these fields by NAME (data binding)
 * and converts text to int/double/boolean/List automatically.
 * Author: sandeeprsuthar
 */
public class Student {
    private int id;
    private String name;
    private String email;
    private String branch;
    private double cgpa;
    private String gender;
    private List<String> skills = new ArrayList<>();
    private boolean willingToRelocate;
    private String preferredCity;

    public Student() {
    }

    public Student(int id, String name, String email, String branch, double cgpa, String gender, List<String> skills, boolean relocate, String city) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.branch = branch;
        this.cgpa = cgpa;
        this.gender = gender;
        this.skills = new ArrayList<>(skills);
        this.willingToRelocate = relocate;
        this.preferredCity = city;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public boolean isWillingToRelocate() { return willingToRelocate; }
    public void setWillingToRelocate(boolean willingToRelocate) { this.willingToRelocate = willingToRelocate; }
    public String getPreferredCity() { return preferredCity; }
    public void setPreferredCity(String preferredCity) { this.preferredCity = preferredCity; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', email='" + email + "', branch='" + branch + "', cgpa=" + cgpa
                + ", gender='" + gender + "', skills=" + skills + ", relocate=" + willingToRelocate + ", city='" + preferredCity + "'}";
    }
}
