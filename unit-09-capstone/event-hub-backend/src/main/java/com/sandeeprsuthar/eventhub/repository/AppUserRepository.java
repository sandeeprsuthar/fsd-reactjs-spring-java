package com.sandeeprsuthar.eventhub.repository;

import com.sandeeprsuthar.eventhub.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Author: sandeeprsuthar */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
