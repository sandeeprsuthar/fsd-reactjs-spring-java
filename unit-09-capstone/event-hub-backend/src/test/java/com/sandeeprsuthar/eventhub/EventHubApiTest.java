package com.sandeeprsuthar.eventhub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end API tests with real JWTs (H2 database).
 * Author: sandeeprsuthar
 */
@SpringBootTest
@AutoConfigureMockMvc
class EventHubApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private String token(String user, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(body);
        return "Bearer " + node.get("token").asText();
    }

    @Test
    @DisplayName("events are public; booking needs a token")
    void publicAndProtected() throws Exception {
        mvc.perform(get("/api/events")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(post("/api/events/2/registration")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("wrong password -> 401, tampered token -> 401")
    void badLogin() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"sandeep\",\"password\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        String t = token("sandeep", "Student@123");
        mvc.perform(get("/api/my/registrations").header("Authorization", t.substring(0, t.length() - 3) + "abc"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("student books the last seat; the next student gets 409 full; admin sees attendees")
    void seats() throws Exception {
        String sandeep = token("sandeep", "Student@123");
        mvc.perform(post("/api/events/2/registration").header("Authorization", sandeep))
                .andExpect(status().isOk()).andExpect(jsonPath("$.seatsLeft").value(0)).andExpect(jsonPath("$.registeredByMe").value(true));
        String reg = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"kavya\",\"password\":\"Kavya@2026\",\"fullName\":\"Kavya Joshi\",\"branch\":\"IT\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String kavya = "Bearer " + json.readTree(reg).get("token").asText();
        mvc.perform(post("/api/events/2/registration").header("Authorization", kavya))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("Spring Boot + React Workshop is full"));
        mvc.perform(get("/api/events/2/attendees").header("Authorization", kavya)).andExpect(status().isForbidden());
        mvc.perform(get("/api/events/2/attendees").header("Authorization", token("admin", "Admin@123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
    }
}
