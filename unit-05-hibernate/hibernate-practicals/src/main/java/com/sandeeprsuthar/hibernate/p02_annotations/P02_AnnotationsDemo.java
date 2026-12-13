package com.sandeeprsuthar.hibernate.p02_annotations;

import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * P02 - Configuration with hibernate.properties + annotated classes (no XML), and what hbm2ddl generates.
 * Scenario: HR department stores employee records.
 * The program also reads the table structure back from MySQL metadata to show the DDL result.
 * Author: sandeeprsuthar
 */
public class P02_AnnotationsDemo {

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Employee.class)) {

            factory.inTransaction(session -> {                       // opens session + transaction, commits at the end
                Employee e1 = new Employee("E1001", "Sandeep Suthar", "sandeep@techsoft.in", Employee.Designation.DEVELOPER, new BigDecimal("65000.00"), LocalDate.of(2026, 7, 1));
                e1.setBio("Java and React developer. Loves building REST APIs.");
                e1.setLoginCountThisSession(7);
                session.persist(e1);
                session.persist(new Employee("E1002", "Kavya Joshi", "kavya@techsoft.in", Employee.Designation.TEAM_LEAD, new BigDecimal("98000.00"), LocalDate.of(2023, 1, 16)));
                session.persist(new Employee("E1003", "Mehul Desai", "mehul@techsoft.in", Employee.Designation.TRAINEE, new BigDecimal("22000.00"), LocalDate.of(2026, 12, 1)));
            });

            printTableStructure(factory, "employees");

            try (Session session = factory.openSession()) {
                Employee e = session.get(Employee.class, 1);
                System.out.println("Loaded: " + e);
                System.out.println("@Transient loginCountThisSession after reload = " + e.getLoginCountThisSession() + " (was 7, never stored)");
                Object designation = session.createNativeQuery("select designation from employees where emp_id = 1", Object.class).getSingleResult();
                System.out.println("Raw value in MySQL for @Enumerated(STRING): '" + designation + "'");
            }
        }
    }

    private static void printTableStructure(SessionFactory factory, String table) {
        try (Session session = factory.openSession()) {
            session.doWork((Connection con) -> {
                System.out.println("Columns created by hbm2ddl for table '" + table + "':");
                try (ResultSet rs = con.getMetaData().getColumns(con.getCatalog(), null, table, null)) {
                    while (rs.next()) {
                        System.out.printf("  %-12s %-10s size=%-6s nullable=%s%n", rs.getString("COLUMN_NAME"), rs.getString("TYPE_NAME"),
                                rs.getString("COLUMN_SIZE"), rs.getString("IS_NULLABLE"));
                    }
                }
            });
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P02_AnnotationsDemo.java > Run 'P02_AnnotationsDemo.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p02_annotations.P02_AnnotationsDemo
--------------------------------------------------------------------------------
Hibernate: drop table if exists employees
Hibernate: create table employees (emp_id integer not null auto_increment, joined_on date, salary decimal(10,2), emp_code varchar(8) not null, full_name varchar(60) not null, email varchar(80), bio longtext, designation enum ('DEVELOPER','MANAGER','TEAM_LEAD','TRAINEE'), primary key (emp_id)) engine=InnoDB
Hibernate: alter table employees add constraint UKr596sd8j8adqk6ae3nm8xy46 unique (emp_code)
Hibernate: alter table employees add constraint UKj9xgmd0ya5jmus09o0b8pqrpb unique (email)
Hibernate: insert into employees (bio,emp_code,designation,email,joined_on,full_name,salary) values (?,?,?,?,?,?,?)
Hibernate: insert into employees (bio,emp_code,designation,email,joined_on,full_name,salary) values (?,?,?,?,?,?,?)
Hibernate: insert into employees (bio,emp_code,designation,email,joined_on,full_name,salary) values (?,?,?,?,?,?,?)
Columns created by hbm2ddl for table 'employees':
  emp_id       INT        size=10     nullable=NO
  joined_on    DATE       size=10     nullable=YES
  salary       DECIMAL    size=10     nullable=YES
  emp_code     VARCHAR    size=8      nullable=NO
  full_name    VARCHAR    size=60     nullable=NO
  email        VARCHAR    size=80     nullable=YES
  bio          LONGTEXT   size=2147483647 nullable=YES
  designation  ENUM       size=9      nullable=YES
Hibernate: select e1_0.emp_id,e1_0.bio,e1_0.emp_code,e1_0.designation,e1_0.email,e1_0.joined_on,e1_0.full_name,e1_0.salary from employees e1_0 where e1_0.emp_id=?
Loaded: Employee[1 E1001 Sandeep Suthar DEVELOPER Rs.65000.00 joined 2026-07-01]
@Transient loginCountThisSession after reload = 0 (was 7, never stored)
Hibernate: select designation from employees where emp_id = 1
Raw value in MySQL for @Enumerated(STRING): 'DEVELOPER'
*/
