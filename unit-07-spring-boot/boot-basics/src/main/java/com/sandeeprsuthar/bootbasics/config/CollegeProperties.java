package com.sandeeprsuthar.bootbasics.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * P01 - Type-safe configuration: every "college.*" key in application.yml is bound to this record
 * (better than many separate @Value fields).
 * Author: sandeeprsuthar
 */
@ConfigurationProperties(prefix = "college")
public record CollegeProperties(String name, String city, List<String> departments, Admission admission) {

    public record Admission(int maxSeats, boolean open) {
    }
}
