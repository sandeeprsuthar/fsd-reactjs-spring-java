package com.sandeeprsuthar.hibernate.p03_crud_dao;

import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import org.hibernate.SessionFactory;

/**
 * P03 (Lab 7) - CRUD operations with Hibernate using the DAO pattern: college library management.
 * Create -> Read (by id, all, by author) -> Update -> business operation with rollback -> Delete.
 * Author: sandeeprsuthar
 */
public class P03_CrudDaoLab7 {

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Book.class)) {
            BookDao dao = new BookDaoImpl(factory);

            System.out.println("== CREATE ==");
            dao.save(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 799.00, 3));
            dao.save(new Book("978-1617294945", "Spring in Action", "Craig Walls", 890.00, 2));
            dao.save(new Book("978-1491954621", "Learning React", "Alex Banks", 650.00, 1));
            Book jcip = dao.save(new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz", 720.00, 2));
            System.out.println("Saved, last generated id = " + jcip.getId());
            dao.findAll().forEach(b -> System.out.println("  " + b));

            System.out.println("== READ ==");
            System.out.println("findById(2)  -> " + dao.findById(2L).map(Book::getTitle).orElse("not found"));
            System.out.println("findById(99) -> " + dao.findById(99L).map(Book::getTitle).orElse("not found"));
            System.out.println("findByAuthor(\"Joshua Bloch\") -> " + dao.findByAuthor("Joshua Bloch"));

            System.out.println("== UPDATE ==");
            Book book = dao.findById(1L).orElseThrow();       // detached object (its session is closed)
            book.setPrice(749.00);
            book.setCopies(5);
            dao.update(book);
            System.out.println("After update -> " + dao.findById(1L).orElseThrow());

            System.out.println("== ISSUE BOOK (transaction + rollback) ==");
            dao.issueBook(3L);
            System.out.println("Issued 'Learning React', copies now " + dao.findById(3L).orElseThrow().getCopies());
            try {
                dao.issueBook(3L);
            } catch (IllegalStateException e) {
                System.out.println("Second issue refused: " + e.getMessage());
            }

            System.out.println("== DELETE ==");
            System.out.println("deleteById(4)  -> " + dao.deleteById(4L));
            System.out.println("deleteById(44) -> " + dao.deleteById(44L));

            System.out.println("== FINAL TABLE ==");
            dao.findAll().forEach(b -> System.out.println("  " + b));
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P03_CrudDaoLab7.java > Run 'P03_CrudDaoLab7.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p03_crud_dao.P03_CrudDaoLab7
--------------------------------------------------------------------------------
Hibernate: drop table if exists books
Hibernate: create table books (copies integer not null, price float(53) not null, id bigint not null auto_increment, isbn varchar(20) not null, author varchar(60), title varchar(100) not null, primary key (id)) engine=InnoDB
Hibernate: alter table books add constraint UKkibbepcitr0a3cpk3rfr7nihn unique (isbn)
== CREATE ==
Hibernate: insert into books (author,copies,isbn,price,title) values (?,?,?,?,?)
Hibernate: insert into books (author,copies,isbn,price,title) values (?,?,?,?,?)
Hibernate: insert into books (author,copies,isbn,price,title) values (?,?,?,?,?)
Hibernate: insert into books (author,copies,isbn,price,title) values (?,?,?,?,?)
Saved, last generated id = 4
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 order by b1_0.id
  #1 Effective Java               Joshua Bloch       Rs. 799.00 copies=3
  #2 Spring in Action             Craig Walls        Rs. 890.00 copies=2
  #3 Learning React               Alex Banks         Rs. 650.00 copies=1
  #4 Java Concurrency in Practice Brian Goetz        Rs. 720.00 copies=2
== READ ==
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
findById(2)  -> Spring in Action
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
findById(99) -> not found
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.author=?
findByAuthor("Joshua Bloch") -> [#1 Effective Java               Joshua Bloch       Rs. 799.00 copies=3]
== UPDATE ==
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
Hibernate: update books set author=?,copies=?,isbn=?,price=?,title=? where id=?
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
After update -> #1 Effective Java               Joshua Bloch       Rs. 749.00 copies=5
== ISSUE BOOK (transaction + rollback) ==
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
Hibernate: update books set author=?,copies=?,isbn=?,price=?,title=? where id=?
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
Issued 'Learning React', copies now 0
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
  [DAO] transaction rolled back: 'Learning React' has no copies left
Second issue refused: 'Learning React' has no copies left
== DELETE ==
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
Hibernate: delete from books where id=?
deleteById(4)  -> true
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 where b1_0.id=?
deleteById(44) -> false
== FINAL TABLE ==
Hibernate: select b1_0.id,b1_0.author,b1_0.copies,b1_0.isbn,b1_0.price,b1_0.title from books b1_0 order by b1_0.id
  #1 Effective Java               Joshua Bloch       Rs. 749.00 copies=5
  #2 Spring in Action             Craig Walls        Rs. 890.00 copies=2
  #3 Learning React               Alex Banks         Rs. 650.00 copies=0
*/
