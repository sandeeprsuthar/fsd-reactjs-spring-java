package com.sandeeprsuthar.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Automatic checks of the security rules (H2 database, sample users from DataInitializer).
 *   httpBasic(user, password) -> real login through the filter chain
 *   @WithMockUser             -> pretend a user with given authorities is already logged in
 * Author: sandeeprsuthar
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityRulesTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("public endpoint works without login")
    void publicInfo() throws Exception {
        mvc.perform(get("/api/public/info")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("no credentials -> 401, wrong password -> 401")
    void unauthenticated() throws Exception {
        mvc.perform(get("/api/courses")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/courses").with(httpBasic("sandeep", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("student can read courses but cannot create one (403)")
    void studentRules() throws Exception {
        mvc.perform(get("/api/courses").with(httpBasic("sandeep", "Student@123"))).andExpect(status().isOk());
        mvc.perform(post("/api/courses").with(httpBasic("sandeep", "Student@123"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"IT603\",\"title\":\"Cloud\"}")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("student sees own marks, not another student's")
    void ownMarksOnly() throws Exception {
        mvc.perform(get("/api/marks/sandeep").with(httpBasic("sandeep", "Student@123"))).andExpect(status().isOk());
        mvc.perform(get("/api/marks/priya").with(httpBasic("sandeep", "Student@123"))).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "prof.test", authorities = {"ROLE_FACULTY", "marks:write"})
    @DisplayName("faculty (mock user) can enter marks")
    void facultyEntersMarks() throws Exception {
        mvc.perform(put("/api/marks/IT601/priya").contentType(MediaType.APPLICATION_JSON).content("{\"marks\":95}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.marks").value(95));
    }

    @Test
    @DisplayName("only admin reaches /api/admin/users")
    void adminOnly() throws Exception {
        mvc.perform(get("/api/admin/users").with(httpBasic("prof.mehta", "Faculty@123"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users").with(httpBasic("admin", "Admin@123"))).andExpect(status().isOk());
    }
}
