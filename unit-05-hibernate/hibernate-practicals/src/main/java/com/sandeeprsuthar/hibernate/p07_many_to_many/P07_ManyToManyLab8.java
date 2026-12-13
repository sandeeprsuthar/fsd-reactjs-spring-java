package com.sandeeprsuthar.hibernate.p07_many_to_many;

import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 * P07 (Lab 8 part 3) - Many-to-many bidirectional mapping: an online learning platform.
 * One learner joins many courses, one course has many learners -> link table "enrollments".
 * Author: sandeeprsuthar
 */
public class P07_ManyToManyLab8 {

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Learner.class, OnlineCourse.class)) {

            System.out.println("== Enroll learners (cascade PERSIST saves the courses) ==");
            factory.inTransaction(s -> {
                OnlineCourse react = new OnlineCourse("React.js", 2999);
                OnlineCourse boot = new OnlineCourse("Spring Boot", 3499);
                OnlineCourse sql = new OnlineCourse("MySQL", 1499);
                Learner sandeep = new Learner("Sandeep");
                Learner priya = new Learner("Priya");
                Learner rahul = new Learner("Rahul");
                sandeep.enroll(react);
                sandeep.enroll(boot);
                sandeep.enroll(sql);
                priya.enroll(react);
                priya.enroll(boot);
                rahul.enroll(sql);
                s.persist(sandeep);
                s.persist(priya);
                s.persist(rahul);
            });

            printReport(factory, "After enrollment");

            System.out.println("== Link table rows (learner_id, course_id) ==");
            try (Session s = factory.openSession()) {
                s.createNativeQuery("select learner_id, course_id from enrollments order by learner_id, course_id", Object[].class)
                        .list().forEach(r -> System.out.print("(" + r[0] + "," + r[1] + ") "));
                System.out.println();
            }

            System.out.println("== Sandeep drops MySQL, Rahul joins React.js ==");
            factory.inTransaction(s -> {
                Learner sandeep = s.createQuery("from Learner where name = 'Sandeep'", Learner.class).getSingleResult();
                Learner rahul = s.createQuery("from Learner where name = 'Rahul'", Learner.class).getSingleResult();
                OnlineCourse mysql = s.createQuery("from OnlineCourse where title = 'MySQL'", OnlineCourse.class).getSingleResult();
                OnlineCourse react = s.createQuery("from OnlineCourse where title = 'React.js'", OnlineCourse.class).getSingleResult();
                sandeep.drop(mysql);
                rahul.enroll(react);
            });
            printReport(factory, "After changes");

            System.out.println("== Revenue per course (HQL join + group by) ==");
            try (Session s = factory.openSession()) {
                s.createQuery("select c.title, count(l), count(l) * c.fee as revenue from OnlineCourse c left join c.learners l group by c.title, c.fee order by revenue desc", Object[].class)
                        .list().forEach(r -> System.out.printf("  %-12s learners=%d revenue=Rs.%,d%n", r[0], r[1], r[2]));
            }
        }
    }

    private static void printReport(SessionFactory factory, String title) {
        System.out.println("-- " + title + " --");
        try (Session s = factory.openSession()) {
            s.createQuery("select distinct l from Learner l left join fetch l.courses order by l.name", Learner.class).list()
                    .forEach(l -> System.out.println("  " + l.getName() + " -> " + l.getCourses()));
            s.createQuery("select distinct c from OnlineCourse c left join fetch c.learners order by c.title", OnlineCourse.class).list()
                    .forEach(c -> System.out.println("  " + c.getTitle() + " <- " + c.getLearners()));
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P07_ManyToManyLab8.java > Run 'P07_ManyToManyLab8.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p07_many_to_many.P07_ManyToManyLab8
--------------------------------------------------------------------------------
Hibernate: alter table enrollments drop foreign key FK7hcubi1serv7x2vmqh52ousoa
Hibernate: alter table enrollments drop foreign key FKo85vbykd9fjtjh601si1xn9x4
Hibernate: drop table if exists enrollments
Hibernate: drop table if exists learners
Hibernate: drop table if exists online_courses
Hibernate: create table enrollments (course_id bigint not null, learner_id bigint not null, primary key (course_id, learner_id)) engine=InnoDB
Hibernate: create table learners (id bigint not null auto_increment, name varchar(255), primary key (id)) engine=InnoDB
Hibernate: create table online_courses (fee integer not null, id bigint not null auto_increment, title varchar(255), primary key (id)) engine=InnoDB
Hibernate: alter table online_courses add constraint UK6qrbg31hnq9746tqmvlav6s18 unique (title)
Hibernate: alter table enrollments add constraint FK7hcubi1serv7x2vmqh52ousoa foreign key (course_id) references online_courses (id)
Hibernate: alter table enrollments add constraint FKo85vbykd9fjtjh601si1xn9x4 foreign key (learner_id) references learners (id)
== Enroll learners (cascade PERSIST saves the courses) ==
Hibernate: insert into learners (name) values (?)
Hibernate: insert into online_courses (fee,title) values (?,?)
Hibernate: insert into online_courses (fee,title) values (?,?)
Hibernate: insert into online_courses (fee,title) values (?,?)
Hibernate: insert into learners (name) values (?)
Hibernate: insert into learners (name) values (?)
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
-- After enrollment --
Hibernate: select distinct l1_0.id,c1_0.learner_id,c1_1.id,c1_1.fee,c1_1.title,l1_0.name from learners l1_0 left join enrollments c1_0 on l1_0.id=c1_0.learner_id left join online_courses c1_1 on c1_1.id=c1_0.course_id order by l1_0.name
  Priya -> [Spring Boot, React.js]
  Rahul -> [MySQL]
  Sandeep -> [Spring Boot, React.js, MySQL]
Hibernate: select distinct oc1_0.id,oc1_0.fee,l1_0.course_id,l1_1.id,l1_1.name,oc1_0.title from online_courses oc1_0 left join enrollments l1_0 on oc1_0.id=l1_0.course_id left join learners l1_1 on l1_1.id=l1_0.learner_id order by oc1_0.title
  MySQL <- [Rahul, Sandeep]
  React.js <- [Priya, Sandeep]
  Spring Boot <- [Priya, Sandeep]
== Link table rows (learner_id, course_id) ==
Hibernate: select learner_id, course_id from enrollments order by learner_id, course_id
(1,1) (1,2) (1,3) (2,1) (2,2) (3,3) 
== Sandeep drops MySQL, Rahul joins React.js ==
Hibernate: select l1_0.id,l1_0.name from learners l1_0 where l1_0.name='Sandeep'
Hibernate: select l1_0.id,l1_0.name from learners l1_0 where l1_0.name='Rahul'
Hibernate: select oc1_0.id,oc1_0.fee,oc1_0.title from online_courses oc1_0 where oc1_0.title='MySQL'
Hibernate: select oc1_0.id,oc1_0.fee,oc1_0.title from online_courses oc1_0 where oc1_0.title='React.js'
Hibernate: select c1_0.learner_id,c1_1.id,c1_1.fee,c1_1.title from enrollments c1_0 join online_courses c1_1 on c1_1.id=c1_0.course_id where c1_0.learner_id=?
Hibernate: select l1_0.course_id,l1_1.id,l1_1.name from enrollments l1_0 join learners l1_1 on l1_1.id=l1_0.learner_id where l1_0.course_id=?
Hibernate: select c1_0.learner_id,c1_1.id,c1_1.fee,c1_1.title from enrollments c1_0 join online_courses c1_1 on c1_1.id=c1_0.course_id where c1_0.learner_id=?
Hibernate: select l1_0.course_id,l1_1.id,l1_1.name from enrollments l1_0 join learners l1_1 on l1_1.id=l1_0.learner_id where l1_0.course_id=?
Hibernate: delete from enrollments where learner_id=? and course_id=?
Hibernate: insert into enrollments (learner_id,course_id) values (?,?)
-- After changes --
Hibernate: select distinct l1_0.id,c1_0.learner_id,c1_1.id,c1_1.fee,c1_1.title,l1_0.name from learners l1_0 left join enrollments c1_0 on l1_0.id=c1_0.learner_id left join online_courses c1_1 on c1_1.id=c1_0.course_id order by l1_0.name
  Priya -> [React.js, Spring Boot]
  Rahul -> [React.js, MySQL]
  Sandeep -> [React.js, Spring Boot]
Hibernate: select distinct oc1_0.id,oc1_0.fee,l1_0.course_id,l1_1.id,l1_1.name,oc1_0.title from online_courses oc1_0 left join enrollments l1_0 on oc1_0.id=l1_0.course_id left join learners l1_1 on l1_1.id=l1_0.learner_id order by oc1_0.title
  MySQL <- [Rahul]
  React.js <- [Rahul, Sandeep, Priya]
  Spring Boot <- [Sandeep, Priya]
== Revenue per course (HQL join + group by) ==
Hibernate: select oc1_0.title,count(l1_0.learner_id),(count(l1_0.learner_id)*oc1_0.fee) from online_courses oc1_0 left join enrollments l1_0 on oc1_0.id=l1_0.course_id group by oc1_0.title,oc1_0.fee order by 3 desc
  React.js     learners=3 revenue=Rs.8,997
  Spring Boot  learners=2 revenue=Rs.6,998
  MySQL        learners=1 revenue=Rs.1,499
*/
