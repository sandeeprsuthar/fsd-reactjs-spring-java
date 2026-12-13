package com.sandeeprsuthar.hibernate.p04_object_states;

import jakarta.persistence.*;

/**
 * P04 - Bank account entity used to show the life cycle of a Hibernate object.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String holder;

    private double balance;

    protected Account() {
    }

    public Account(String holder, double balance) {
        this.holder = holder;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public String getHolder() { return holder; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public void setHolder(String holder) { this.holder = holder; }

    @Override
    public String toString() {
        return "Account[" + id + ", " + holder + ", Rs." + balance + "]";
    }
}
