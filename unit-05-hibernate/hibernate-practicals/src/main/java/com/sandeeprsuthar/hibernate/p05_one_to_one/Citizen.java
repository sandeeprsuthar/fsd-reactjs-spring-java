package com.sandeeprsuthar.hibernate.p05_one_to_one;

import jakarta.persistence.*;

/**
 * P05 - Owning side of a one-to-one relationship: the "citizens" table holds the foreign key aadhaar_id.
 *   cascade = ALL      saving / deleting a citizen also saves / deletes the card
 *   orphanRemoval      setting the card to null deletes the old card row
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "citizens")
public class Citizen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String city;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "aadhaar_id", unique = true)          // foreign key column in "citizens"
    private AadhaarCard aadhaar;

    protected Citizen() {
    }

    public Citizen(String name, String city) {
        this.name = name;
        this.city = city;
    }

    /** Keeps BOTH sides of the bidirectional relationship in sync. */
    public void setAadhaar(AadhaarCard card) {
        if (this.aadhaar != null) this.aadhaar.setCitizen(null);
        this.aadhaar = card;
        if (card != null) card.setCitizen(this);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public AadhaarCard getAadhaar() { return aadhaar; }
}
