package com.sandeeprsuthar.hibernate.p08_hql_queries;

import com.sandeeprsuthar.hibernate.p06_one_to_many.Department;
import com.sandeeprsuthar.hibernate.p06_one_to_many.StaffMember;
import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * P08 (extra) - Querying with Hibernate: HQL, projections into a DTO, pagination, aggregate functions,
 * bulk update, native SQL and the type-safe Criteria API. Scenario: a college payroll report.
 * HQL uses CLASS and FIELD names (StaffMember, salary), not table/column names.
 * Author: sandeeprsuthar
 */
public class P08_HqlAndCriteria {

    /** A DTO (data transfer object) filled directly by the query: "select new ..." */
    public record SalaryRow(String name, String department, double salary) {
    }

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Department.class, StaffMember.class)) {
            factory.inTransaction(s -> {
                String[][] data = {
                        {"Information Technology", "Prof. Mehta:HOD:145000", "Prof. Shah:Assistant Professor:82000", "Prof. Rao:Assistant Professor:79000", "Ravi Patel:Lab Assistant:31000"},
                        {"Computer Engineering", "Prof. Desai:HOD:150000", "Prof. Iyer:Associate Professor:110000", "Neha Joshi:Lab Assistant:30000"},
                        {"Electronics", "Prof. Bhatt:HOD:140000", "Prof. Nair:Assistant Professor:76000"}};
                for (String[] d : data) {
                    Department dept = new Department(d[0], "Main campus");
                    for (int i = 1; i < d.length; i++) {
                        String[] p = d[i].split(":");
                        dept.addStaff(new StaffMember(p[0], p[1], Double.parseDouble(p[2])));
                    }
                    s.persist(dept);
                }
            });

            try (Session s = factory.openSession()) {
                System.out.println("1) WHERE + named parameter + ORDER BY: Assistant Professors");
                s.createQuery("from StaffMember m where m.role = :role order by m.salary desc", StaffMember.class)
                        .setParameter("role", "Assistant Professor").list()
                        .forEach(m -> System.out.println("   " + m));

                System.out.println("2) Projection into a DTO record with JOIN (select new ...)");
                List<SalaryRow> rows = s.createQuery(
                        "select new com.sandeeprsuthar.hibernate.p08_hql_queries.P08_HqlAndCriteria$SalaryRow(m.name, d.name, m.salary) " +
                                "from StaffMember m join m.department d where m.salary > :min order by m.salary desc", SalaryRow.class)
                        .setParameter("min", 100000.0).list();
                rows.forEach(r -> System.out.println("   " + r));

                System.out.println("3) Aggregates with GROUP BY / HAVING (departments with more than 2 staff)");
                s.createQuery("select d.name, count(m), avg(m.salary), max(m.salary) from Department d join d.staff m " +
                                "group by d.name having count(m) > 2 order by d.name", Object[].class).list()
                        .forEach(r -> System.out.printf("   %-24s count=%d avg=%.0f max=%.0f%n", r[0], r[1], r[2], r[3]));

                System.out.println("4) Pagination: page 2 (size 3) of staff sorted by name");
                s.createQuery("select m.name from StaffMember m order by m.name", String.class)
                        .setFirstResult(3).setMaxResults(3).list()
                        .forEach(n -> System.out.println("   " + n));

                System.out.println("5) Single value + LIKE: " + s.createQuery("select count(m) from StaffMember m where m.name like 'Prof.%'", Long.class).getSingleResult() + " professors");

                System.out.println("6) Criteria API (type-safe, built in Java code): staff earning 75,000-1,20,000");
                CriteriaBuilder cb = s.getCriteriaBuilder();
                CriteriaQuery<StaffMember> cq = cb.createQuery(StaffMember.class);
                Root<StaffMember> root = cq.from(StaffMember.class);
                cq.select(root).where(cb.between(root.get("salary"), 75000.0, 120000.0)).orderBy(cb.asc(root.get("salary")));
                s.createQuery(cq).list().forEach(m -> System.out.println("   " + m));

                System.out.println("7) Native SQL (real table/column names)");
                s.createNativeQuery("select d.name, sum(s.salary) from departments d join staff s on s.dept_id = d.id group by d.name order by 2 desc", Object[].class)
                        .list().forEach(r -> System.out.printf("   %-24s Rs.%,.0f per month%n", r[0], ((Number) r[1]).doubleValue()));
            }

            System.out.println("8) Bulk UPDATE with HQL: 10% raise for Lab Assistants");
            int updated = factory.fromTransaction(s -> s.createMutationQuery("update StaffMember m set m.salary = m.salary * 1.10 where m.role = 'Lab Assistant'").executeUpdate());
            System.out.println("   rows updated = " + updated);
            try (Session s = factory.openSession()) {
                s.createQuery("from StaffMember m where m.role = 'Lab Assistant'", StaffMember.class).list()
                        .forEach(m -> System.out.println("   " + m));
            }
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P08_HqlAndCriteria.java > Run 'P08_HqlAndCriteria.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p08_hql_queries.P08_HqlAndCriteria
--------------------------------------------------------------------------------
Hibernate: alter table staff drop foreign key FKit442l781hp6idqx7hsffdmmk
Hibernate: drop table if exists departments
Hibernate: drop table if exists staff
Hibernate: create table departments (id bigint not null auto_increment, name varchar(40) not null, location varchar(255), primary key (id)) engine=InnoDB
Hibernate: create table staff (salary float(53) not null, dept_id bigint, id bigint not null auto_increment, name varchar(255), role varchar(255), primary key (id)) engine=InnoDB
Hibernate: alter table departments add constraint UKj6cwks7xecs5jov19ro8ge3qk unique (name)
Hibernate: alter table staff add constraint FKit442l781hp6idqx7hsffdmmk foreign key (dept_id) references departments (id)
Hibernate: insert into departments (location,name) values (?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into departments (location,name) values (?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into departments (location,name) values (?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
Hibernate: insert into staff (dept_id,name,role,salary) values (?,?,?,?)
1) WHERE + named parameter + ORDER BY: Assistant Professors
Hibernate: select sm1_0.id,sm1_0.dept_id,sm1_0.name,sm1_0.role,sm1_0.salary from staff sm1_0 where sm1_0.role=? order by sm1_0.salary desc
   Prof. Shah (Assistant Professor, Rs.82000)
   Prof. Rao (Assistant Professor, Rs.79000)
   Prof. Nair (Assistant Professor, Rs.76000)
2) Projection into a DTO record with JOIN (select new ...)
Hibernate: select sm1_0.name,d1_0.name,sm1_0.salary from staff sm1_0 join departments d1_0 on d1_0.id=sm1_0.dept_id where sm1_0.salary>? order by sm1_0.salary desc
   SalaryRow[name=Prof. Desai, department=Computer Engineering, salary=150000.0]
   SalaryRow[name=Prof. Mehta, department=Information Technology, salary=145000.0]
   SalaryRow[name=Prof. Bhatt, department=Electronics, salary=140000.0]
   SalaryRow[name=Prof. Iyer, department=Computer Engineering, salary=110000.0]
3) Aggregates with GROUP BY / HAVING (departments with more than 2 staff)
Hibernate: select d1_0.name,count(s1_0.id),avg(s1_0.salary),max(s1_0.salary) from departments d1_0 join staff s1_0 on d1_0.id=s1_0.dept_id group by d1_0.name having count(s1_0.id)>2 order by d1_0.name
   Computer Engineering     count=3 avg=96667 max=150000
   Information Technology   count=4 avg=84250 max=145000
4) Pagination: page 2 (size 3) of staff sorted by name
Hibernate: select sm1_0.name from staff sm1_0 order by sm1_0.name limit ?,?
   Prof. Iyer
   Prof. Mehta
   Prof. Nair
Hibernate: select count(sm1_0.id) from staff sm1_0 where sm1_0.name like 'Prof.%'
5) Single value + LIKE: 7 professors
6) Criteria API (type-safe, built in Java code): staff earning 75,000-1,20,000
Hibernate: select sm1_0.id,sm1_0.dept_id,sm1_0.name,sm1_0.role,sm1_0.salary from staff sm1_0 where sm1_0.salary between ? and ? order by sm1_0.salary
   Prof. Nair (Assistant Professor, Rs.76000)
   Prof. Rao (Assistant Professor, Rs.79000)
   Prof. Shah (Assistant Professor, Rs.82000)
   Prof. Iyer (Associate Professor, Rs.110000)
7) Native SQL (real table/column names)
Hibernate: select d.name, sum(s.salary) from departments d join staff s on s.dept_id = d.id group by d.name order by 2 desc
   Information Technology   Rs.337,000 per month
   Computer Engineering     Rs.290,000 per month
   Electronics              Rs.216,000 per month
8) Bulk UPDATE with HQL: 10% raise for Lab Assistants
Hibernate: update staff sm1_0 set salary=(sm1_0.salary*1.10) where sm1_0.role='Lab Assistant'
   rows updated = 2
Hibernate: select sm1_0.id,sm1_0.dept_id,sm1_0.name,sm1_0.role,sm1_0.salary from staff sm1_0 where sm1_0.role='Lab Assistant'
   Ravi Patel (Lab Assistant, Rs.34100)
   Neha Joshi (Lab Assistant, Rs.33000)
*/
