package com.sandeeprsuthar.hibernate.p04_object_states;

import com.sandeeprsuthar.hibernate.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * P04 - Hibernate object states (entity life cycle) with a bank account:
 *
 *   TRANSIENT  --persist()-->  PERSISTENT  --session.close() / detach()-->  DETACHED
 *       ^                        |   ^                                         |
 *       |                     remove()  \------------- merge() ----------------/
 *       |                        v
 *       \-------------------  REMOVED (deleted at commit)
 *
 *   - Transient : new object, Hibernate does not know it, no id, no row.
 *   - Persistent: attached to an open Session; ANY change is saved at commit automatically (dirty checking).
 *   - Detached  : had a row, but its Session is closed; changes are ignored until merge().
 *   - Removed   : scheduled for DELETE at commit.
 * Also shows the first-level cache (same Session returns the same object without a second SELECT).
 * Author: sandeeprsuthar
 */
public class P04_ObjectStates {

    public static void main(String[] args) {
        try (SessionFactory factory = HibernateUtil.buildSessionFactory(Account.class)) {

            // 1. TRANSIENT
            Account acc = new Account("Sandeep Suthar", 5000);
            System.out.println("1) TRANSIENT : " + acc + " (id is null, no row in DB)");

            // 2. PERSISTENT
            Session s1 = factory.openSession();
            Transaction tx = s1.beginTransaction();
            s1.persist(acc);
            System.out.println("2) PERSISTENT: contains(acc) = " + s1.contains(acc) + ", id = " + acc.getId());
            acc.setBalance(5500);                       // no update() call
            System.out.println("   changed balance to 5500 while persistent -> Hibernate will UPDATE at commit:");
            tx.commit();

            // first-level cache
            Account a1 = s1.get(Account.class, acc.getId());
            System.out.println("   get() inside the same session returns the cached object (no SELECT above): same object = " + (a1 == acc));

            // 3. DETACHED
            s1.close();
            acc.setBalance(99999);                      // ignored: nobody is tracking the object
            System.out.println("3) DETACHED  : session closed, set balance 99999 in memory only");
            try (Session s2 = factory.openSession()) {
                System.out.println("   balance in DB = " + s2.get(Account.class, acc.getId()).getBalance());
            }

            // 4. merge(): detached -> persistent
            try (Session s3 = factory.openSession()) {
                Transaction t3 = s3.beginTransaction();
                acc.setBalance(6000);
                Account managed = s3.merge(acc);
                System.out.println("4) merge()   : returned object is persistent = " + s3.contains(managed) + ", original stays detached = " + !s3.contains(acc));
                t3.commit();
            }
            try (Session s4 = factory.openSession()) {
                System.out.println("   balance in DB after merge = " + s4.get(Account.class, acc.getId()).getBalance());
            }

            // 5. REMOVED
            try (Session s5 = factory.openSession()) {
                Transaction t5 = s5.beginTransaction();
                Account toDelete = s5.get(Account.class, acc.getId());
                s5.remove(toDelete);
                System.out.println("5) REMOVED   : contains = " + s5.contains(toDelete) + " (DELETE runs at commit)");
                t5.commit();
            }
            try (Session s6 = factory.openSession()) {
                System.out.println("   get() after delete -> " + s6.get(Account.class, acc.getId()));
            }

            // 6. rollback keeps the database unchanged
            try (Session s7 = factory.openSession()) {
                Transaction t7 = s7.beginTransaction();
                s7.persist(new Account("Temporary", 1));
                t7.rollback();
                System.out.println("6) rollback  : rows in accounts = " + s7.createQuery("select count(a) from Account a", Long.class).getSingleResult());
            }
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P04_ObjectStates.java > Run 'P04_ObjectStates.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p04_object_states.P04_ObjectStates
--------------------------------------------------------------------------------
Hibernate: drop table if exists accounts
Hibernate: create table accounts (balance float(53) not null, id bigint not null auto_increment, holder varchar(255), primary key (id)) engine=InnoDB
1) TRANSIENT : Account[null, Sandeep Suthar, Rs.5000.0] (id is null, no row in DB)
Hibernate: insert into accounts (balance,holder) values (?,?)
2) PERSISTENT: contains(acc) = true, id = 1
   changed balance to 5500 while persistent -> Hibernate will UPDATE at commit:
Hibernate: update accounts set balance=?,holder=? where id=?
   get() inside the same session returns the cached object (no SELECT above): same object = true
3) DETACHED  : session closed, set balance 99999 in memory only
Hibernate: select a1_0.id,a1_0.balance,a1_0.holder from accounts a1_0 where a1_0.id=?
   balance in DB = 5500.0
Hibernate: select a1_0.id,a1_0.balance,a1_0.holder from accounts a1_0 where a1_0.id=?
4) merge()   : returned object is persistent = true, original stays detached = true
Hibernate: update accounts set balance=?,holder=? where id=?
Hibernate: select a1_0.id,a1_0.balance,a1_0.holder from accounts a1_0 where a1_0.id=?
   balance in DB after merge = 6000.0
Hibernate: select a1_0.id,a1_0.balance,a1_0.holder from accounts a1_0 where a1_0.id=?
5) REMOVED   : contains = false (DELETE runs at commit)
Hibernate: delete from accounts where id=?
Hibernate: select a1_0.id,a1_0.balance,a1_0.holder from accounts a1_0 where a1_0.id=?
   get() after delete -> null
Hibernate: insert into accounts (balance,holder) values (?,?)
Hibernate: select count(a1_0.id) from accounts a1_0
6) rollback  : rows in accounts = 0
*/
