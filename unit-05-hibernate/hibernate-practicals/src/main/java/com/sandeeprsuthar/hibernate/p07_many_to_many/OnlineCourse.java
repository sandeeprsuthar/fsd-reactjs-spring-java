package com.sandeeprsuthar.hibernate.p07_many_to_many;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * P07 - Inverse side of the many-to-many relationship (mappedBy = "courses").
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "online_courses")
public class OnlineCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String title;

    private int fee;

    @ManyToMany(mappedBy = "courses")
    private Set<Learner> learners = new LinkedHashSet<>();

    protected OnlineCourse() {
    }

    public OnlineCourse(String title, int fee) {
        this.title = title;
        this.fee = fee;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getFee() { return fee; }
    public Set<Learner> getLearners() { return learners; }

    @Override
    public String toString() { return title; }
}
