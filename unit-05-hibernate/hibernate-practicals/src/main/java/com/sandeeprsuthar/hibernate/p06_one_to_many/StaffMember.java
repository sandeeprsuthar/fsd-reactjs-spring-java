package com.sandeeprsuthar.hibernate.p06_one_to_many;

import jakarta.persistence.*;

/**
 * P06 - "Many" side: many staff members belong to one department.
 * @ManyToOne + @JoinColumn creates the foreign key column dept_id in the staff table.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "staff")
public class StaffMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String role;

    private double salary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id")
    private Department department;

    protected StaffMember() {
    }

    public StaffMember(String name, String role, double salary) {
        this.name = name;
        this.role = role;
        this.salary = salary;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    public Department getDepartment() { return department; }
    void setDepartment(Department department) { this.department = department; }

    @Override
    public String toString() {
        return name + " (" + role + ", Rs." + (long) salary + ")";
    }
}
