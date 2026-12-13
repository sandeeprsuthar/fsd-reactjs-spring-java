package com.sandeeprsuthar.eventhub.model;

import jakarta.persistence.*;

/**
 * A user account (role STUDENT or ADMIN). Password is a BCrypt hash.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "users")
public class AppUser {

    public enum Role { STUDENT, ADMIN }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 60)
    private String fullName;

    @Column(length = 5)
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role;

    protected AppUser() {
    }

    public AppUser(String username, String password, String fullName, String branch, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.branch = branch;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getBranch() { return branch; }
    public Role getRole() { return role; }
}
