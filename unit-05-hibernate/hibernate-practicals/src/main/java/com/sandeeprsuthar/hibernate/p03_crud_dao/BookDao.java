package com.sandeeprsuthar.hibernate.p03_crud_dao;

import java.util.List;
import java.util.Optional;

/**
 * P03 (Lab 7) - DAO (Data Access Object) interface: the rest of the application talks to this interface
 * and never sees Hibernate, sessions or SQL. The implementation can be swapped (JDBC, JPA, a mock for tests).
 * Author: sandeeprsuthar
 */
public interface BookDao {
    Book save(Book book);                       // Create

    Optional<Book> findById(Long id);           // Read one

    List<Book> findAll();                       // Read all

    List<Book> findByAuthor(String author);     // Read with a condition

    Book update(Book book);                     // Update

    boolean deleteById(Long id);                // Delete

    void issueBook(Long id);                    // business operation: copies - 1, fails if none left
}
