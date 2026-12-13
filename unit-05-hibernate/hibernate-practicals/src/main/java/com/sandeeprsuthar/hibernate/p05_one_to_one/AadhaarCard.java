package com.sandeeprsuthar.hibernate.p05_one_to_one;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * P05 - Inverse side: mappedBy = "aadhaar" means "the foreign key is managed by Citizen.aadhaar",
 * so the "aadhaar_cards" table gets NO extra column. This makes the relationship bidirectional:
 * card.getCitizen() works as well as citizen.getAadhaar().
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "aadhaar_cards")
public class AadhaarCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 14, unique = true, nullable = false)
    private String number;

    private LocalDate issuedOn;

    @OneToOne(mappedBy = "aadhaar")
    private Citizen citizen;

    protected AadhaarCard() {
    }

    public AadhaarCard(String number, LocalDate issuedOn) {
        this.number = number;
        this.issuedOn = issuedOn;
    }

    public Long getId() { return id; }
    public String getNumber() { return number; }
    public LocalDate getIssuedOn() { return issuedOn; }
    public Citizen getCitizen() { return citizen; }
    void setCitizen(Citizen citizen) { this.citizen = citizen; }
}
