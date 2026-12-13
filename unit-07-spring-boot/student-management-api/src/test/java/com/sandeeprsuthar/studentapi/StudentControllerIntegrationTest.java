package com.sandeeprsuthar.studentapi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests: the whole application (controller -> service -> repository -> H2 database) is started
 * and HTTP requests are simulated with MockMvc. Runs automatically with "mvn test" - no MySQL needed.
 * Author: sandeeprsuthar
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private static final String NEW_STUDENT = """
            {"rollNo":"22IT001","name":"Sandeep Suthar","email":"Sandeep@DDU.ac.in","cgpa":8.75,"admissionYear":2022,"departmentCode":"IT"}""";

    @Test
    @Order(1)
    @DisplayName("GET /api/students returns the 6 sample students, 5 per page")
    void listFirstPage() throws Exception {
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @Order(2)
    @DisplayName("POST creates a student: 201, Location header, lower-case email, grade A+")
    void create() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(NEW_STUDENT))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/students/7")))
                .andExpect(jsonPath("$.email").value("sandeep@ddu.ac.in"))
                .andExpect(jsonPath("$.grade").value("A+"))
                .andExpect(jsonPath("$.departmentName").value("Information Technology"));
    }

    @Test
    @Order(3)
    @DisplayName("POST the same roll number again: 409 Conflict")
    void duplicate() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(NEW_STUDENT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Roll number 22IT001 already exists"));
    }

    @Test
    @Order(4)
    @DisplayName("POST invalid data: 400 with one message per field")
    void validation() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rollNo\":\"X1\",\"name\":\"\",\"email\":\"bad\",\"cgpa\":11,\"admissionYear\":2030,\"departmentCode\":\"IT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.rollNo").value("rollNo must look like 22IT001"))
                .andExpect(jsonPath("$.fieldErrors.cgpa").value("cgpa must be 0-10"))
                .andExpect(jsonPath("$.fieldErrors", aMapWithSize(5)));
    }

    @Test
    @Order(5)
    @DisplayName("PATCH changes only CGPA")
    void patchCgpa() throws Exception {
        mvc.perform(patch("/api/students/7").contentType(MediaType.APPLICATION_JSON).content("{\"cgpa\":9.2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cgpa").value(9.2))
                .andExpect(jsonPath("$.grade").value("O"))
                .andExpect(jsonPath("$.name").value("Sandeep Suthar"));
    }

    @Test
    @Order(6)
    @DisplayName("DELETE returns 204, then GET returns 404")
    void deleteThenNotFound() throws Exception {
        mvc.perform(delete("/api/students/7")).andExpect(status().isNoContent());
        mvc.perform(get("/api/students/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with id 7 not found"));
    }

    @Test
    @Order(7)
    @DisplayName("GET /stats groups by department, best average first")
    void stats() throws Exception {
        mvc.perform(get("/api/students/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].departmentCode").value("IT"))
                .andExpect(jsonPath("$", hasSize(3)));
    }
}
