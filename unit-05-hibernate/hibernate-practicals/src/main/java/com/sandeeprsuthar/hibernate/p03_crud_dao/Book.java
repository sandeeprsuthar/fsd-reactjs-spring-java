package com.sandeeprsuthar.hibernate.p03_crud_dao;

import jakarta.persistence.*;

/**
 * P03 (Lab 7) - Entity for the library management example.
 * Author: sandeeprsuthar
 */
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 60)
    private String author;

    private double price;

    private int copies;

    protected Book() {
    }

    public Book(String isbn, String title, String author, double price, int copies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.price = price;
        this.copies = copies;
    }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getCopies() { return copies; }
    public void setCopies(int copies) { this.copies = copies; }

    @Override
    public String toString() {
        return String.format("#%d %-28s %-18s Rs.%7.2f copies=%d", id, title, author, price, copies);
    }
}
