# Unit 5 – Hibernate ORM

Author: **sandeeprsuthar** · Lab experiments **7** and **8**

One Maven project (`hibernate-practicals/`) with one package per practical. It uses Hibernate 6.6 and the MySQL database `fsd_hibernate`, which is created automatically.

| # | Practical | Main class (package `com.sandeeprsuthar.hibernate`) | Real-world scenario |
|---|-----------|------------------------------------------------------|---------------------|
| P01 | XML configuration (`hibernate.cfg.xml`) + XML mapping file (`Student.hbm.xml`), SessionFactory/Session/Transaction | `p01_xml_config.P01_XmlConfigDemo` | Exam cell student records |
| P02 | JPA annotations, `hibernate.properties`, hbm2ddl – generated table structure | `p02_annotations.P02_AnnotationsDemo` | HR employee records |
| P03 | **Lab 7** – CRUD with the DAO pattern, transactions and rollback | `p03_crud_dao.P03_CrudDaoLab7` | College library |
| P04 | Object states: transient, persistent, detached, removed; dirty checking; merge; first-level cache | `p04_object_states.P04_ObjectStates` | Bank account |
| P05 | **Lab 8** – one-to-one (owning + inverse side, cascade, orphanRemoval, LAZY) | `p05_one_to_one.P05_OneToOne` | Citizen ↔ Aadhaar card |
| P06 | **Lab 8** – one-to-many / many-to-one bidirectional, LazyInitializationException, JOIN FETCH | `p06_one_to_many.P06_OneToManyLab8` | Department ↔ staff |
| P07 | **Lab 8** – many-to-many with a link table | `p07_many_to_many.P07_ManyToManyLab8` | Learners ↔ online courses |
| P08 | Extra: HQL, DTO projection, GROUP BY/HAVING, pagination, Criteria API, native SQL, bulk update | `p08_hql_queries.P08_HqlAndCriteria` | College payroll report |

Each main class ends with an `OUTPUT` block. Lines that start with `Hibernate:` are the SQL statements Hibernate generated. When you run the program you will also see Hibernate's start-up log in red in the console. That is normal and was left out of the OUTPUT blocks.

## Configuration files (`src/main/resources`)
- `hibernate.properties`: JDBC URL, user, password, `show_sql` and `hbm2ddl.auto`. Every practical reads this file. **Change `hibernate.connection.password` to your MySQL password.**
- `hibernate.cfg.xml` + `Student.hbm.xml`: the XML way, used only by P01.
- `hbm2ddl.auto` values: `create` (drop and create on each run, used here), `create-drop`, `update`, `validate`, `none`.

## Steps in IntelliJ IDEA
1. Install **MySQL Server 8** and start it. Remember the root password. (The database is created automatically through `createDatabaseIfNotExist=true`.)
2. In IntelliJ: *File > Open…* → select the `hibernate-practicals` folder (the one with `pom.xml`) → **Trust Project**. IntelliJ imports it as a Maven project and downloads Hibernate and the MySQL driver; watch the progress bar at the bottom.
3. *File > Project Structure > Project* → set **SDK** to JDK 17 or 21.
4. Open `src/main/resources/hibernate.properties` and set your MySQL user name and password.
5. Open a practical, e.g. `p03_crud_dao/P03_CrudDaoLab7.java`, then click the green ▶ next to `main` → **Run**.
6. Check the tables in MySQL Workbench or the IntelliJ *Database* tool window: `use fsd_hibernate; show tables; select * from books;`.

From a terminal you can also run:
`mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.hibernate.p03_crud_dao.P03_CrudDaoLab7`

## Key ideas
- **ORM** maps classes to tables, objects to rows and fields to columns. Hibernate writes the SQL.
- **Core API:** `Configuration` → `SessionFactory` (one per app) → `Session` (one per unit of work) → `Transaction`, plus `Query`.
- **Relationship owner:** the side with `@JoinColumn`/`@JoinTable` owns the foreign key. The other side uses `mappedBy`. Keep both sides in sync with helper methods (`addStaff`, `enroll`).
- **Fetching:** `LAZY` loads a relationship only when it is used, inside an open session. Use `JOIN FETCH` when you know you need it.
