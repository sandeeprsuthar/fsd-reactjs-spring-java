package com.sandeeprsuthar.studentapi.mapper;

import com.sandeeprsuthar.studentapi.dto.StudentPatchRequest;
import com.sandeeprsuthar.studentapi.dto.StudentRequest;
import com.sandeeprsuthar.studentapi.dto.StudentResponse;
import com.sandeeprsuthar.studentapi.model.Department;
import com.sandeeprsuthar.studentapi.model.Student;
import org.springframework.stereotype.Component;

/**
 * Mapper layer: converts between DTOs and entities in ONE place.
 * (Libraries such as MapStruct generate this code; writing it by hand shows exactly what happens.)
 * Author: sandeeprsuthar
 */
@Component
public class StudentMapper {

    public Student toEntity(StudentRequest r, Department department) {
        Student s = new Student();
        copy(r, s, department);
        return s;
    }

    /** PUT: replace every field */
    public void copy(StudentRequest r, Student s, Department department) {
        s.setRollNo(r.rollNo());
        s.setName(r.name());
        s.setEmail(r.email().toLowerCase());
        s.setCgpa(r.cgpa());
        s.setAdmissionYear(r.admissionYear());
        s.setDepartment(department);
    }

    /** PATCH: change only fields that were sent */
    public void patch(StudentPatchRequest r, Student s, Department departmentOrNull) {
        if (r.name() != null) s.setName(r.name());
        if (r.email() != null) s.setEmail(r.email().toLowerCase());
        if (r.cgpa() != null) s.setCgpa(r.cgpa());
        if (departmentOrNull != null) s.setDepartment(departmentOrNull);
    }

    public StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getRollNo(), s.getName(), s.getEmail(), s.getCgpa(), grade(s.getCgpa()),
                s.getAdmissionYear(), s.getDepartment().getCode(), s.getDepartment().getName(), s.getCreatedAt());
    }

    static String grade(double cgpa) {
        if (cgpa >= 9) return "O";
        if (cgpa >= 8) return "A+";
        if (cgpa >= 7) return "A";
        if (cgpa >= 6) return "B";
        return "C";
    }
}
