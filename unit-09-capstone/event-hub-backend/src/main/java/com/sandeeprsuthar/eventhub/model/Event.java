package com.sandeeprsuthar.eventhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A campus event with limited seats. One event has many registrations.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "events")
public class Event {

    public enum Category { HACKATHON, WORKSHOP, SEMINAR, FEST }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(length = 400)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private Category category;

    private String venue;

    private LocalDateTime startsAt;

    private int seats;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Registration> registrations = new ArrayList<>();

    protected Event() {
    }

    public Event(String title, String description, Category category, String venue, LocalDateTime startsAt, int seats) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.venue = venue;
        this.startsAt = startsAt;
        this.seats = seats;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public String getVenue() { return venue; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public int getSeats() { return seats; }
    public List<Registration> getRegistrations() { return registrations; }
}
