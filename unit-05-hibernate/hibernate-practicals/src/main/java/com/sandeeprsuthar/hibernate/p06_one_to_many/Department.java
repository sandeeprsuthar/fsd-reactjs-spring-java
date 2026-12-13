package com.sandeeprsuthar.hibernate.p06_one_to_many;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * P06 - "One" side of a bidirectional one-to-many relationship.
 * mappedBy = "department": the foreign key column (dept_id) lives in the employees table and is
 * controlled by StaffMember.department (the "many" side is the owner).
 * No orphanRemoval here, because staff can be TRANSFERRED to another department
 * (with orphanRemoval, removing a member from one list would delete the row).
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String name;

    private String location;

    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL)
    @OrderBy("salary desc")
    private List<StaffMember> staff = new ArrayList<>();

    protected Department() {
    }

    public Department(String name, String location) {
        this.name = name;
        this.location = location;
    }

    /** helper methods keep both sides consistent */
    public void addStaff(StaffMember m) {
        staff.add(m);
        m.setDepartment(this);
    }

    public void removeStaff(StaffMember m) {
        staff.remove(m);
        m.setDepartment(null);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public List<StaffMember> getStaff() { return staff; }
}
