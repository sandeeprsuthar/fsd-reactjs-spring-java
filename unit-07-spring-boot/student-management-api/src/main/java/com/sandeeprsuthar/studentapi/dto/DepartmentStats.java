package com.sandeeprsuthar.studentapi.dto;

/**
 * Projection filled by a JPQL "select new" query (see StudentRepository.departmentStats).
 * Author: sandeeprsuthar
 */
public record DepartmentStats(String departmentCode, long students, double averageCgpa, double topCgpa) {
}
