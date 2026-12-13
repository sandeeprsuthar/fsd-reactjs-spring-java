package com.sandeeprsuthar.hibernate.p07_many_to_many;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * P07 - Owning side of a many-to-many relationship. @JoinTable creates the link table
 * "enrollments" with two foreign keys (learner_id, course_id). A Set avoids duplicate rows.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "learners")
public class Learner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})      // never cascade REMOVE in many-to-many
    @JoinTable(name = "enrollments",
            joinColumns = @JoinColumn(name = "learner_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    private Set<OnlineCourse> courses = new LinkedHashSet<>();

    protected Learner() {
    }

    public Learner(String name) {
        this.name = name;
    }

    public void enroll(OnlineCourse c) {
        courses.add(c);
        c.getLearners().add(this);
    }

    public void drop(OnlineCourse c) {
        courses.remove(c);
        c.getLearners().remove(this);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Set<OnlineCourse> getCourses() { return courses; }

    @Override
    public String toString() { return name; }
}
