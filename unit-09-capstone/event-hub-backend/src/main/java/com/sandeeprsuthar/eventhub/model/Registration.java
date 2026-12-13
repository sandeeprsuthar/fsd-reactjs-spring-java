package com.sandeeprsuthar.eventhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Link between a user and an event (a seat). A user can register only once per event (unique constraint).
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "registrations", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "user_id"}))
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    private LocalDateTime registeredAt = LocalDateTime.now().withNano(0);

    protected Registration() {
    }

    public Registration(Event event, AppUser user) {
        this.event = event;
        this.user = user;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public AppUser getUser() { return user; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
}
