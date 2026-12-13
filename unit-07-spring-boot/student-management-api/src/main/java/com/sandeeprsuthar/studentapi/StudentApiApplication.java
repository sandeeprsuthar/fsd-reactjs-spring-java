package com.sandeeprsuthar.studentapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lab 11 - Student Management REST API (Spring Boot + Spring Data JPA + MySQL).
 *
 * Layered architecture (each layer only talks to the layer below it):
 *
 *   Client (Postman / React)  --JSON-->  controller  (HTTP: URLs, status codes, @Valid DTOs)
 *                                          |  DTO  (StudentRequest / StudentResponse - what the API exposes)
 *                                        service     (business rules, @Transactional)
 *                                          |  mapper (DTO <-> entity)
 *                                        repository  (Spring Data JPA interface - no SQL written by hand)
 *                                          |  model  (@Entity classes = tables)
 *                                        MySQL
 * Author: sandeeprsuthar
 */
@SpringBootApplication
public class StudentApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentApiApplication.class, args);
    }
}
