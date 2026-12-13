package com.sandeeprsuthar.eventhub.repository;

import com.sandeeprsuthar.eventhub.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/** Author: sandeeprsuthar */
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    long countByEventId(Long eventId);

    boolean existsByEventIdAndUserUsername(Long eventId, String username);

    Optional<Registration> findByEventIdAndUserUsername(Long eventId, String username);

    @Query("select r from Registration r join fetch r.event where r.user.username = :username order by r.event.startsAt")
    List<Registration> findMine(String username);

    @Query("select r from Registration r join fetch r.user where r.event.id = :eventId order by r.registeredAt")
    List<Registration> attendees(Long eventId);
}
