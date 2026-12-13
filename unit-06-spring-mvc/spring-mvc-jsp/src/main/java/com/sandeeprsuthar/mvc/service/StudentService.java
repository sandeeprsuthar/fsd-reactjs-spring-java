package com.sandeeprsuthar.mvc.service;

import com.sandeeprsuthar.mvc.model.Student;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service layer with an in-memory store (Spring Boot + JPA replaces this with MySQL in unit 7).
 * Author: sandeeprsuthar
 */
@Service
public class StudentService {
    private final Map<Integer, Student> store = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public StudentService() {
        save(new Student(0, "Priya Shah", "priya@ddu.ac.in", "IT", 9.10, "Female", List.of("Java", "React"), true, "Pune"));
        save(new Student(0, "Rahul Patel", "rahul@ddu.ac.in", "CE", 6.40, "Male", List.of("Python"), false, "Ahmedabad"));
        save(new Student(0, "Kavya Joshi", "kavya@ddu.ac.in", "IT", 8.05, "Female", List.of("Spring Boot", "MySQL"), true, "Bengaluru"));
    }

    public Student save(Student s) {
        s.setId(nextId.getAndIncrement());
        store.put(s.getId(), s);
        return s;
    }

    public List<Student> findAll() {
        return store.values().stream().sorted((a, b) -> a.getId() - b.getId()).toList();
    }

    public Optional<Student> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Student> search(String branch, double minCgpa) {
        return findAll().stream()
                .filter(s -> branch.equals("ALL") || s.getBranch().equals(branch))
                .filter(s -> s.getCgpa() >= minCgpa).toList();
    }
}
