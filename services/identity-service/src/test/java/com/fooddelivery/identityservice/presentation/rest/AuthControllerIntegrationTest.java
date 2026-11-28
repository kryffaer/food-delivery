package com.fooddelivery.identityservice.presentation.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Откатывает изменения в БД после теста
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private CustomerRepository customers;

    @Test
    void shouldRegisterCustomer() throws Exception {
        String jsonRequest = """
                {
                    "email": "integration@test.com",
                    "phone": "+79991112233",
                    "password": "secret",
                    "fullName": "Integration Test"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("integration@test.com"));
    }
    @Test
    void registrationHashesPasswordAndLoginIssuesUsableJwt() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"login-test@example.com","phone":"123","password":"test-secret","fullName":"Login Test"}
                """)).andExpect(status().isOk());
        assertTrue(customers.findByEmail("login-test@example.com").orElseThrow().getPasswordHash().startsWith("$2"));

        var response = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"login-test@example.com","password":"test-secret"}
                """)).andExpect(status().isOk()).andReturn().getResponse();
        String token = json.readTree(response.getContentAsByteArray()).get("token").asText();
        mockMvc.perform(get("/api/v1/addresses").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/addresses")).andExpect(status().isUnauthorized());
    }
}
