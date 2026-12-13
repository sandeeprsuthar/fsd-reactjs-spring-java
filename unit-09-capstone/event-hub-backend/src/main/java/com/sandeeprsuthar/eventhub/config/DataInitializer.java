package com.sandeeprsuthar.eventhub.config;

import com.sandeeprsuthar.eventhub.model.AppUser;
import com.sandeeprsuthar.eventhub.model.Event;
import com.sandeeprsuthar.eventhub.model.Registration;
import com.sandeeprsuthar.eventhub.repository.AppUserRepository;
import com.sandeeprsuthar.eventhub.repository.EventRepository;
import com.sandeeprsuthar.eventhub.repository.RegistrationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sample data on first start. Logins: admin / Admin@123, sandeep / Student@123, priya / Student@123, rahul / Student@123
 * Author: sandeeprsuthar
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppUserRepository users;
    private final EventRepository events;
    private final RegistrationRepository registrations;
    private final PasswordEncoder encoder;

    public DataInitializer(AppUserRepository users, EventRepository events, RegistrationRepository registrations, PasswordEncoder encoder) {
        this.users = users;
        this.events = events;
        this.registrations = registrations;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        String student = encoder.encode("Student@123");
        users.saveAll(List.of(new AppUser("admin", encoder.encode("Admin@123"), "Event Coordinator", null, AppUser.Role.ADMIN),
                new AppUser("sandeep", student, "Sandeep Suthar", "IT", AppUser.Role.STUDENT),
                new AppUser("priya", student, "Priya Shah", "IT", AppUser.Role.STUDENT),
                new AppUser("rahul", student, "Rahul Patel", "CE", AppUser.Role.STUDENT)));
        Event hack = new Event("Code Sprint 24h Hackathon", "Build a full stack app in 24 hours. Teams of 2-4. Prizes worth Rs. 50,000.",
                Event.Category.HACKATHON, "IT Seminar Hall", LocalDateTime.of(2027, 1, 22, 9, 0), 60);
        Event spring = new Event("Spring Boot + React Workshop", "Hands-on: REST API with Spring Boot, front end with React and JWT login.",
                Event.Category.WORKSHOP, "Lab C-204", LocalDateTime.of(2027, 1, 9, 10, 0), 3);
        Event ai = new Event("AI in Healthcare - Guest Seminar", "Talk by an industry expert on ML models used in hospitals.",
                Event.Category.SEMINAR, "Main Auditorium", LocalDateTime.of(2027, 1, 15, 14, 30), 200);
        Event fest = new Event("Tech Fest 2027 - Robo Race", "Line-follower and maze robots compete for the trophy.",
                Event.Category.FEST, "Sports Ground", LocalDateTime.of(2027, 2, 12, 11, 0), 40);
        events.saveAll(List.of(hack, spring, ai, fest));
        registrations.saveAll(List.of(new Registration(spring, users.findByUsername("priya").orElseThrow()),
                new Registration(spring, users.findByUsername("rahul").orElseThrow()),
                new Registration(hack, users.findByUsername("priya").orElseThrow())));
        log.info("Sample data loaded: 4 users, 4 events, 3 registrations");
    }
}
