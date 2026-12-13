package com.sandeeprsuthar.eventhub.service;

import com.sandeeprsuthar.eventhub.dto.Dtos.*;
import com.sandeeprsuthar.eventhub.exception.ApiException;
import com.sandeeprsuthar.eventhub.model.AppUser;
import com.sandeeprsuthar.eventhub.model.Event;
import com.sandeeprsuthar.eventhub.model.Registration;
import com.sandeeprsuthar.eventhub.repository.AppUserRepository;
import com.sandeeprsuthar.eventhub.repository.EventRepository;
import com.sandeeprsuthar.eventhub.repository.RegistrationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business rules: no double registration, no registration when the event is full, cancel only your own seat.
 * Author: sandeeprsuthar
 */
@Service
@Transactional(readOnly = true)
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final EventRepository events;
    private final RegistrationRepository registrations;
    private final AppUserRepository users;

    public EventService(EventRepository events, RegistrationRepository registrations, AppUserRepository users) {
        this.events = events;
        this.registrations = registrations;
        this.users = users;
    }

    public List<EventResponse> all(String usernameOrNull) {
        return events.findAllByOrderByStartsAtAsc().stream().map(e -> toResponse(e, usernameOrNull)).toList();
    }

    public EventResponse one(Long id, String usernameOrNull) {
        return toResponse(get(id), usernameOrNull);
    }

    @Transactional
    public EventResponse create(EventRequest r) {
        Event e = events.save(new Event(r.title(), r.description(), r.category(), r.venue(), r.startsAt(), r.seats()));
        log.info("Event created: #{} {}", e.getId(), e.getTitle());
        return toResponse(e, null);
    }

    @Transactional
    public void delete(Long id) {
        events.delete(get(id));
        log.info("Event deleted: #{}", id);
    }

    @Transactional
    public EventResponse register(Long eventId, String username) {
        Event e = get(eventId);
        if (registrations.existsByEventIdAndUserUsername(eventId, username))
            throw new ApiException(HttpStatus.CONFLICT, "You are already registered for " + e.getTitle());
        if (registrations.countByEventId(eventId) >= e.getSeats())
            throw new ApiException(HttpStatus.CONFLICT, e.getTitle() + " is full");
        AppUser user = users.findByUsername(username).orElseThrow();
        registrations.save(new Registration(e, user));
        log.info("{} registered for #{} {}", username, eventId, e.getTitle());
        return toResponse(e, username);
    }

    @Transactional
    public EventResponse cancel(Long eventId, String username) {
        Registration r = registrations.findByEventIdAndUserUsername(eventId, username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You are not registered for this event"));
        registrations.delete(r);
        registrations.flush();
        log.info("{} cancelled #{}", username, eventId);
        return toResponse(get(eventId), username);
    }

    public List<RegistrationResponse> mine(String username) {
        return registrations.findMine(username).stream()
                .map(r -> new RegistrationResponse(r.getEvent().getId(), r.getEvent().getTitle(), r.getEvent().getStartsAt(), r.getEvent().getVenue(), r.getRegisteredAt()))
                .toList();
    }

    public List<AttendeeResponse> attendees(Long eventId) {
        get(eventId);
        return registrations.attendees(eventId).stream()
                .map(r -> new AttendeeResponse(r.getUser().getUsername(), r.getUser().getFullName(), r.getUser().getBranch(), r.getRegisteredAt()))
                .toList();
    }

    private Event get(Long id) {
        return events.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event " + id + " not found"));
    }

    private EventResponse toResponse(Event e, String username) {
        long taken = registrations.countByEventId(e.getId());
        boolean mine = username != null && registrations.existsByEventIdAndUserUsername(e.getId(), username);
        return new EventResponse(e.getId(), e.getTitle(), e.getDescription(), e.getCategory().name(), e.getVenue(), e.getStartsAt(),
                e.getSeats(), taken, e.getSeats() - taken, mine);
    }
}
