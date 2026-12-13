package com.sandeeprsuthar.hibernate.p06_one_to_many;

import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import org.hibernate.LazyInitializationException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * P06 (Lab 8 part 2) - One-to-many / many-to-one bidirectional mapping: college departments and their staff.
 * Shows cascade persist, navigation in both directions, LAZY loading, the LazyInitializationException,
 * JOIN FETCH (fixes the N+1 problem), moving a member between departments and deleting a member.
 * Author: sandeeprsuthar
 */
public class P06_OneToManyLab8 {

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Department.class, StaffMember.class)) {

            System.out.println("== Save 2 departments with staff (one persist per department, cascade does the rest) ==");
            factory.inTransaction(s -> {
                Department it = new Department("Information Technology", "Block C");
                it.addStaff(new StaffMember("Prof. Mehta", "HOD", 145000));
                it.addStaff(new StaffMember("Prof. Shah", "Assistant Professor", 82000));
                it.addStaff(new StaffMember("Ravi Patel", "Lab Assistant", 31000));
                Department ce = new Department("Computer Engineering", "Block B");
                ce.addStaff(new StaffMember("Prof. Desai", "HOD", 150000));
                ce.addStaff(new StaffMember("Prof. Iyer", "Associate Professor", 110000));
                s.persist(it);
                s.persist(ce);
            });

            System.out.println("== one -> many: department.getStaff() (loaded lazily, ordered by @OrderBy salary desc) ==");
            try (Session s = factory.openSession()) {
                Department it = s.get(Department.class, 1L);
                System.out.println(it.getName() + " staff: " + it.getStaff());
            }

            System.out.println("== many -> one: staff.getDepartment() ==");
            try (Session s = factory.openSession()) {
                StaffMember m = s.get(StaffMember.class, 5L);
                System.out.println(m.getName() + " works in " + m.getDepartment().getName() + ", " + m.getDepartment().getLocation());
            }

            System.out.println("== LazyInitializationException: touching a lazy collection after the session is closed ==");
            Department detached;
            try (Session s = factory.openSession()) {
                detached = s.get(Department.class, 2L);
            }
            try {
                detached.getStaff().size();
            } catch (LazyInitializationException e) {
                System.out.println("Caught: " + e.getClass().getSimpleName() + " - " + e.getMessage().split(":")[0]);
            }

            System.out.println("== JOIN FETCH: departments + staff in ONE query ==");
            try (Session s = factory.openSession()) {
                List<Department> all = s.createQuery("select distinct d from Department d join fetch d.staff order by d.name", Department.class).list();
                all.forEach(d -> System.out.println("  " + d.getName() + " (" + d.getStaff().size() + "): " + d.getStaff()));
            }

            System.out.println("== Transfer Prof. Shah from IT to CE, delete the lab assistant ==");
            factory.inTransaction(s -> {
                Department it = s.get(Department.class, 1L);
                Department ce = s.get(Department.class, 2L);
                StaffMember shah = it.getStaff().stream().filter(m -> m.getName().equals("Prof. Shah")).findFirst().orElseThrow();
                it.removeStaff(shah);
                ce.addStaff(shah);
                StaffMember ravi = it.getStaff().stream().filter(m -> m.getRole().equals("Lab Assistant")).findFirst().orElseThrow();
                it.removeStaff(ravi);
                s.remove(ravi);
            });
            try (Session s = factory.openSession()) {
                s.createQuery("select d.name, count(m), sum(m.salary) from Department d left join d.staff m group by d.name order by d.name", Object[].class)
                        .list().forEach(r -> System.out.printf("  %-24s staff=%d salary bill=Rs.%,.0f%n", r[0], r[1], r[2]));
                System.out.println("Rows in staff table: " + s.createQuery("select count(m) from StaffMember m", Long.class).getSingleResult());
            }
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P06_OneToManyLab8.java > Run 'P06_OneToManyLab8.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p06_one_to_many.P06_OneToManyLab8
--------------------------------------------------------------------------------
Hibernate: alter table staff drop foreign key FKit442l781hp6idqx7hsffdmmk
Hibernate: drop table if exists departments
Hibernate: drop table if exists staff
Hibernate: create table departments (id bigint not null auto_increment, name varchar(40) not null, location varchar(255), primary key (id)) engine=InnoDB
Hibernate: create table staff (salary float(53) not null, dept_id bigint, id bigint not null auto_increment, name varchar(255), role varchar(255), primary key (id)) engine=InnoDB
Hibernate: alter table departments add constraint UKj6cwks7xecs5jov19ro8ge3qk unique (name)
Hibernate: alter table staff add constraint FKit442l781hp6idqx7hsffdmmk foreign key (dept_id) references departments (id)
== Save 2 departments with staff (one persist per department, cascade does the rest) ==
Hibernate: insert into departments (location,name) values (?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into departments (location,name) values (?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
== one -> many: department.getStaff() (loaded lazily, ordered by @OrderBy salary desc) ==
Hibernate: select d1_0.id,d1_0.location,d1_0.name from departments d1_0 where d1_0.id=?
Hibernate: select s1_0.dept_id,s1_0.id,s1_0.name,s1_0.role,s1_0.salary from staff s1_0 where s1_0.dept_id=? order by s1_0.salary desc
Information Technology staff: [Prof. Mehta (HOD, Rs.145000), Prof. Shah (Assistant Professor, Rs.82000), Ravi Patel (Lab Assistant, Rs.31000)]
== many -> one: staff.getDepartment() ==
Hibernate: select sm1_0.id,sm1_0.dept_id,sm1_0.name,sm1_0.role,sm1_0.salary from staff sm1_0 where sm1_0.id=?
Hibernate: select d1_0.id,d1_0.location,d1_0.name from departments d1_0 where d1_0.id=?
Prof. Iyer works in Computer Engineering, Block B
== LazyInitializationException: touching a lazy collection after the session is closed ==
Hibernate: select d1_0.id,d1_0.location,d1_0.name from departments d1_0 where d1_0.id=?
Caught: LazyInitializationException - failed to lazily initialize a collection of role
== JOIN FETCH: departments + staff in ONE query ==
Hibernate: select distinct d1_0.id,d1_0.location,d1_0.name,s1_0.dept_id,s1_0.id,s1_0.name,s1_0.role,s1_0.salary from departments d1_0 join staff s1_0 on d1_0.id=s1_0.dept_id order by d1_0.name,s1_0.salary desc
  Computer Engineering (2): [Prof. Desai (HOD, Rs.150000), Prof. Iyer (Associate Professor, Rs.110000)]
  Information Technology (3): [Prof. Mehta (HOD, Rs.145000), Prof. Shah (Assistant Professor, Rs.82000), Ravi Patel (Lab Assistant, Rs.31000)]
== Transfer Prof. Shah from IT to CE, delete the lab assistant ==
Hibernate: select d1_0.id,d1_0.location,d1_0.name from departments d1_0 where d1_0.id=?
Hibernate: select d1_0.id,d1_0.location,d1_0.name from departments d1_0 where d1_0.id=?
Hibernate: select s1_0.dept_id,s1_0.id,s1_0.name,s1_0.role,s1_0.salary from staff s1_0 where s1_0.dept_id=? order by s1_0.salary desc
Hibernate: update staff set dept_id=?,name=?,role=?,salary=? where id=?
Hibernate: delete from staff where id=?
Hibernate: select d1_0.name,count(s1_0.id),sum(s1_0.salary) from departments d1_0 left join staff s1_0 on d1_0.id=s1_0.dept_id group by d1_0.name order by d1_0.name
  Computer Engineering     staff=3 salary bill=Rs.342,000
  Information Technology   staff=1 salary bill=Rs.145,000
Hibernate: select count(sm1_0.id) from staff sm1_0
Rows in staff table: 4
*/
