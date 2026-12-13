package com.sandeeprsuthar.eventhub.repository;

import com.sandeeprsuthar.eventhub.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Author: sandeeprsuthar */
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByOrderByStartsAtAsc();
}
