package com.sandeeprsuthar.hibernate.p05_one_to_one;

import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDate;

/**
 * P05 (Lab 8 part 1) - One-to-one mapping (unidirectional owning side + bidirectional inverse side).
 * Scenario: every citizen has exactly one Aadhaar card.
 * Author: sandeeprsuthar
 */
public class P05_OneToOne {

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Citizen.class, AadhaarCard.class)) {

            System.out.println("== Save citizens: cascade saves the cards too ==");
            factory.inTransaction(s -> {
                Citizen c1 = new Citizen("Sandeep Suthar", "Nadiad");
                c1.setAadhaar(new AadhaarCard("1234 5678 9012", LocalDate.of(2015, 3, 20)));
                Citizen c2 = new Citizen("Priya Shah", "Anand");
                c2.setAadhaar(new AadhaarCard("9876 5432 1098", LocalDate.of(2016, 8, 11)));
                s.persist(c1);                       // only the citizen is persisted explicitly
                s.persist(c2);
            });

            System.out.println("== Navigate owning side: citizen -> card (LAZY) ==");
            try (Session s = factory.openSession()) {
                Citizen c = s.get(Citizen.class, 1L);
                System.out.println("Loaded citizen " + c.getName() + "; card loaded yet? " + Hibernate.isInitialized(c.getAadhaar()));
                System.out.println("Card number: " + c.getAadhaar().getNumber() + " (second SELECT ran only now)");
            }

            System.out.println("== Navigate inverse side: card -> citizen (bidirectional) ==");
            try (Session s = factory.openSession()) {
                AadhaarCard card = s.createQuery("from AadhaarCard where number = :n", AadhaarCard.class)
                        .setParameter("n", "9876 5432 1098").getSingleResult();
                System.out.println("Card " + card.getNumber() + " belongs to " + card.getCitizen().getName() + " of " + card.getCitizen().getCity());
            }

            System.out.println("== JOIN query ==");
            try (Session s = factory.openSession()) {
                s.createQuery("select c.name, a.number from Citizen c join c.aadhaar a order by c.name", Object[].class)
                        .list().forEach(r -> System.out.println("  " + r[0] + " -> " + r[1]));
            }

            System.out.println("== Replace a lost card: orphanRemoval deletes the old card row ==");
            factory.inTransaction(s -> {
                Citizen c = s.get(Citizen.class, 1L);
                c.setAadhaar(new AadhaarCard("1111 2222 3333", LocalDate.of(2026, 12, 13)));
            });
            try (Session s = factory.openSession()) {
                System.out.println("Cards now: " + s.createQuery("select number from AadhaarCard order by id", String.class).list());
            }

            System.out.println("== Delete a citizen: cascade deletes the card ==");
            factory.inTransaction(s -> s.remove(s.get(Citizen.class, 2L)));
            try (Session s = factory.openSession()) {
                System.out.println("citizens=" + s.createQuery("select count(c) from Citizen c", Long.class).getSingleResult()
                        + ", cards=" + s.createQuery("select count(a) from AadhaarCard a", Long.class).getSingleResult());
            }
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P05_OneToOne.java > Run 'P05_OneToOne.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p05_one_to_one.P05_OneToOne
--------------------------------------------------------------------------------
Hibernate: alter table citizens drop foreign key FKm451cxg2umb1pymgjofpvckgt
Hibernate: drop table if exists aadhaar_cards
Hibernate: drop table if exists citizens
Hibernate: create table aadhaar_cards (issuedOn date, id bigint not null auto_increment, number varchar(14) not null, primary key (id)) engine=InnoDB
Hibernate: create table citizens (aadhaar_id bigint, id bigint not null auto_increment, city varchar(255), name varchar(255), primary key (id)) engine=InnoDB
Hibernate: alter table aadhaar_cards add constraint UK6at26p06bncvpk8kiobkev8iq unique (number)
Hibernate: alter table citizens add constraint UKg7ic5egx6l8ptyovavpis5q0n unique (aadhaar_id)
Hibernate: alter table citizens add constraint FKm451cxg2umb1pymgjofpvckgt foreign key (aadhaar_id) references aadhaar_cards (id)
== Save citizens: cascade saves the cards too ==
Hibernate: insert into aadhaar_cards (issuedOn,number) values (?,?)
Hibernate: insert into citizens (aadhaar_id,city,name) values (?,?,?)
Hibernate: insert into aadhaar_cards (issuedOn,number) values (?,?)
Hibernate: insert into citizens (aadhaar_id,city,name) values (?,?,?)
== Navigate owning side: citizen -> card (LAZY) ==
Hibernate: select c1_0.id,c1_0.aadhaar_id,c1_0.city,c1_0.name from citizens c1_0 where c1_0.id=?
Loaded citizen Sandeep Suthar; card loaded yet? false
Hibernate: select ac1_0.id,c1_0.id,c1_0.city,c1_0.name,ac1_0.issuedOn,ac1_0.number from aadhaar_cards ac1_0 left join citizens c1_0 on ac1_0.id=c1_0.aadhaar_id where ac1_0.id=?
Card number: 1234 5678 9012 (second SELECT ran only now)
== Navigate inverse side: card -> citizen (bidirectional) ==
Hibernate: select ac1_0.id,ac1_0.issuedOn,ac1_0.number from aadhaar_cards ac1_0 where ac1_0.number=?
Hibernate: select c1_0.id,c1_0.aadhaar_id,c1_0.city,c1_0.name from citizens c1_0 where c1_0.aadhaar_id=?
Card 9876 5432 1098 belongs to Priya Shah of Anand
== JOIN query ==
Hibernate: select c1_0.name,a1_0.number from citizens c1_0 join aadhaar_cards a1_0 on a1_0.id=c1_0.aadhaar_id order by c1_0.name
  Priya Shah -> 9876 5432 1098
  Sandeep Suthar -> 1234 5678 9012
== Replace a lost card: orphanRemoval deletes the old card row ==
Hibernate: select c1_0.id,c1_0.aadhaar_id,c1_0.city,c1_0.name from citizens c1_0 where c1_0.id=?
Hibernate: select ac1_0.id,c1_0.id,c1_0.city,c1_0.name,ac1_0.issuedOn,ac1_0.number from aadhaar_cards ac1_0 left join citizens c1_0 on ac1_0.id=c1_0.aadhaar_id where ac1_0.id=?
Hibernate: insert into aadhaar_cards (issuedOn,number) values (?,?)
Hibernate: update citizens set aadhaar_id=?,city=?,name=? where id=?
Hibernate: delete from aadhaar_cards where id=?
Hibernate: select ac1_0.number from aadhaar_cards ac1_0 order by ac1_0.id
Cards now: [9876 5432 1098, 1111 2222 3333]
== Delete a citizen: cascade deletes the card ==
Hibernate: select c1_0.id,c1_0.aadhaar_id,c1_0.city,c1_0.name from citizens c1_0 where c1_0.id=?
Hibernate: delete from citizens where id=?
Hibernate: delete from aadhaar_cards where id=?
Hibernate: select count(c1_0.id) from citizens c1_0
Hibernate: select count(ac1_0.id) from aadhaar_cards ac1_0
citizens=1, cards=1
*/
