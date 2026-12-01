package com.rest_api.fs14backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTests {

  @Autowired
  private MockMvc mvc;

  @Autowired
  private ObjectMapper objectMapper;

  private String signup(String email, String role) throws Exception {
    String body = mvc.perform(post("/api/v1/signup").contentType(MediaType.APPLICATION_JSON).content("""
                    {"firstName":"Test","lastName":"User","email":"%s","password":"secret","role":"%s"}
                    """.formatted(email, role)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
    return objectMapper.readTree(body).get("userId").asText();
  }

  private String login(String email, String password) throws Exception {
    String body = mvc.perform(post("/api/v1/login").contentType(MediaType.APPLICATION_JSON).content("""
                    {"email":"%s","password":"%s"}
                    """.formatted(email, password)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
    JsonNode json = objectMapper.readTree(body);
    return json.get("token").asText();
  }

  @Test
  void publicSignupCannotCreateAnAdmin() throws Exception {
    mvc.perform(post("/api/v1/signup").contentType(MediaType.APPLICATION_JSON).content("""
                    {"firstName":"Eve","lastName":"X","email":"eve@example.com","password":"secret","role":"ADMIN"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("USER"));
  }

  @Test
  void protectedRoutesReturn401WithoutAValidToken() throws Exception {
    mvc.perform(get("/api/v1/books")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/v1/books").header("Authorization", "Bearer not-a-real-token"))
            .andExpect(status().isUnauthorized());
  }

  @Test
  void regularUserCannotManageUsersOrBooks() throws Exception {
    signup("reader@example.com", "USER");
    String token = "Bearer " + login("reader@example.com", "secret");

    mvc.perform(get("/api/v1/books").header("Authorization", token)).andExpect(status().isOk());
    mvc.perform(get("/api/v1/users").header("Authorization", token)).andExpect(status().isForbidden());
    mvc.perform(delete("/api/v1/books/" + UUID.randomUUID()).header("Authorization", token))
            .andExpect(status().isForbidden());
  }

  @Test
  void userCanReadOwnProfileButNotSomeoneElses() throws Exception {
    String ownId = signup("self@example.com", "USER");
    String otherId = signup("other@example.com", "USER");
    String token = "Bearer " + login("self@example.com", "secret");

    mvc.perform(get("/api/v1/users/" + ownId).header("Authorization", token)).andExpect(status().isOk());
    mvc.perform(get("/api/v1/users/" + otherId).header("Authorization", token)).andExpect(status().isForbidden());
  }

  @Test
  void seededAdminCanListUsers() throws Exception {
    String token = "Bearer " + login("admin@example.com", "admin-password");
    mvc.perform(get("/api/v1/users").header("Authorization", token)).andExpect(status().isOk());
  }
}
