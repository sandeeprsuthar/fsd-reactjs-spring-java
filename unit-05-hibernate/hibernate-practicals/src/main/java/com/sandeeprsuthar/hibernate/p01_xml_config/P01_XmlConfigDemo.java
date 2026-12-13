package com.sandeeprsuthar.hibernate.p01_xml_config;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

/**
 * P01 - First Hibernate program with XML configuration (hibernate.cfg.xml) and an XML mapping file (Student.hbm.xml).
 * Scenario: the exam cell saves student records without writing any SQL.
 *
 * Hibernate architecture used here:
 *   Configuration -> reads hibernate.properties + hibernate.cfg.xml + mapping files
 *   SessionFactory -> created once; hbm2ddl.auto=create builds the "students" table from the mapping
 *   Session        -> persist(), get(), createQuery()
 *   Transaction    -> groups changes; commit writes them to MySQL
 *
 * Run in IntelliJ: right-click this file > Run 'P01_XmlConfigDemo.main()'
 * Author: sandeeprsuthar
 */
public class P01_XmlConfigDemo {

    public static void main(String[] args) {
        try (SessionFactory factory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory()) {
            System.out.println("SessionFactory ready. Table 'students' created from Student.hbm.xml");

            Long id;
            try (Session session = factory.openSession()) {
                Transaction tx = session.beginTransaction();
                Student s1 = new Student("22IT001", "Sandeep Suthar", "IT", 8.75);
                session.persist(s1);
                session.persist(new Student("22IT002", "Priya Shah", "IT", 9.10));
                session.persist(new Student("22CE003", "Rahul Patel", "CE", 6.40));
                tx.commit();
                id = s1.getId();
                System.out.println("Saved 3 students. Generated id of Sandeep = " + id);
            }

            try (Session session = factory.openSession()) {
                Student found = session.get(Student.class, id);
                System.out.println("get(Student.class, " + id + ") -> " + found);

                List<Student> all = session.createQuery("from Student order by cgpa desc", Student.class).list();
                System.out.println("All students by CGPA:");
                all.forEach(s -> System.out.println("  " + s));
            }
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P01_XmlConfigDemo.java > Run 'P01_XmlConfigDemo.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p01_xml_config.P01_XmlConfigDemo
--------------------------------------------------------------------------------
Hibernate: drop table if exists students
Hibernate: create table students (cgpa float(53), branch varchar(5), student_id bigint not null auto_increment, enrollment_no varchar(10) not null, full_name varchar(60) not null, primary key (student_id)) engine=InnoDB
Hibernate: alter table students add constraint UKs8tive9a852j6yb9bxs0q3374 unique (enrollment_no)
SessionFactory ready. Table 'students' created from Student.hbm.xml
Hibernate: insert into students (branch,cgpa,enrollment_no,full_name) values (?,?,?,?)
Hibernate: insert into students (branch,cgpa,enrollment_no,full_name) values (?,?,?,?)
Hibernate: insert into students (branch,cgpa,enrollment_no,full_name) values (?,?,?,?)
Saved 3 students. Generated id of Sandeep = 1
Hibernate: select s1_0.student_id,s1_0.branch,s1_0.cgpa,s1_0.enrollment_no,s1_0.full_name from students s1_0 where s1_0.student_id=?
get(Student.class, 1) -> Student[id=1, 22IT001, Sandeep Suthar, IT, cgpa=8.75]
Hibernate: select s1_0.student_id,s1_0.branch,s1_0.cgpa,s1_0.enrollment_no,s1_0.full_name from students s1_0 order by s1_0.cgpa desc
All students by CGPA:
  Student[id=2, 22IT002, Priya Shah, IT, cgpa=9.10]
  Student[id=1, 22IT001, Sandeep Suthar, IT, cgpa=8.75]
  Student[id=3, 22CE003, Rahul Patel, CE, cgpa=6.40]
*/
