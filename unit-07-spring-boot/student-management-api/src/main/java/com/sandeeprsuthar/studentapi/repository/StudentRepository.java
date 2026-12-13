package com.sandeeprsuthar.studentapi.repository;

import com.sandeeprsuthar.studentapi.dto.DepartmentStats;
import com.sandeeprsuthar.studentapi.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository layer with Spring Data JPA.
 *   JpaRepository<Student, Long> already gives: save, findById, findAll(Pageable), existsById, deleteById, count ...
 *   Derived queries: the method NAME is turned into JPQL (findByRollNo -> where s.rollNo = ?1)
 *   @Query: write JPQL yourself for anything more complex
 *   @EntityGraph: load the department in the same SELECT (avoids N+1 queries)
 * Author: sandeeprsuthar
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = "department")
    Optional<Student> findByRollNoIgnoreCase(String rollNo);

    boolean existsByRollNoIgnoreCase(String rollNo);

    boolean existsByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "department")
    Page<Student> findByDepartmentCodeIgnoreCaseAndCgpaGreaterThanEqual(String code, double minCgpa, Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Page<Student> findByCgpaGreaterThanEqual(double minCgpa, Pageable pageable);

    @EntityGraph(attributePaths = "department")
    List<Student> findByNameContainingIgnoreCaseOrderByName(String text);

    @Query("""
            select new com.sandeeprsuthar.studentapi.dto.DepartmentStats(d.code, count(s), avg(s.cgpa), max(s.cgpa))
            from Student s join s.department d
            group by d.code
            order by avg(s.cgpa) desc""")
    List<DepartmentStats> departmentStats();

    @Query("select s from Student s join fetch s.department where s.cgpa >= :cgpa order by s.cgpa desc")
    List<Student> toppers(@Param("cgpa") double cgpa);
}
