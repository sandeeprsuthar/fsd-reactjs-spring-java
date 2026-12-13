package com.sandeeprsuthar.hibernate.p03_crud_dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * P03 (Lab 7) - Hibernate implementation of BookDao.
 * Every write runs in a transaction: commit on success, rollback on any exception.
 * Author: sandeeprsuthar
 */
public class BookDaoImpl implements BookDao {

    private final SessionFactory factory;

    public BookDaoImpl(SessionFactory factory) {
        this.factory = factory;
    }

    /** Opens a session + transaction, runs the work, commits or rolls back. */
    private <T> T inTransaction(Function<Session, T> work) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                T result = work.apply(session);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                tx.rollback();
                System.out.println("  [DAO] transaction rolled back: " + e.getMessage());
                throw e;
            }
        }
    }

    @Override
    public Book save(Book book) {
        return inTransaction(s -> {
            s.persist(book);
            return book;
        });
    }

    @Override
    public Optional<Book> findById(Long id) {
        try (Session s = factory.openSession()) {
            return Optional.ofNullable(s.get(Book.class, id));
        }
    }

    @Override
    public List<Book> findAll() {
        try (Session s = factory.openSession()) {
            return s.createQuery("from Book b order by b.id", Book.class).list();
        }
    }

    @Override
    public List<Book> findByAuthor(String author) {
        try (Session s = factory.openSession()) {
            return s.createQuery("from Book b where b.author = :author", Book.class)
                    .setParameter("author", author)          // named parameter: safe from SQL injection
                    .list();
        }
    }

    @Override
    public Book update(Book book) {
        return inTransaction(s -> s.merge(book));            // merge copies a detached object's changes into the DB
    }

    @Override
    public boolean deleteById(Long id) {
        return inTransaction(s -> {
            Book b = s.get(Book.class, id);
            if (b == null) return false;
            s.remove(b);
            return true;
        });
    }

    @Override
    public void issueBook(Long id) {
        inTransaction(s -> {
            Book b = s.get(Book.class, id);
            if (b == null) throw new IllegalArgumentException("No book with id " + id);
            if (b.getCopies() == 0) throw new IllegalStateException("'" + b.getTitle() + "' has no copies left");
            b.setCopies(b.getCopies() - 1);                  // no update() call needed: dirty checking (see P04)
            return null;
        });
    }
}
