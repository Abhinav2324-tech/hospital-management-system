/*
 * Tests patient behavior by checking that the supported HTTP routes return
 * their expected statuses and response data.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class PatientRoutesTests {

    @Autowired
    WebApplicationContext context;

    @Autowired
    FilterChainProxy security;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        // Prepare an independent fixture for the checks in this class.
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
    }

    @Test
    void requiresAuthenticationForPatientList() throws Exception {
        // Exercise requires authentication for patient list and check the expected outcome.
        mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
    }

    @Test
    void requiresAuthenticationForPatientWrites() throws Exception {
        // Exercise requires authentication for patient writes and check the expected outcome.
        mvc.perform(delete("/api/patients/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void validatesRegistrationBeforeCallingTheService() throws Exception {
        // Exercise validates registration before calling the service and check the expected outcome.
        mvc.perform(post("/api/auth/register").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }

    @Test
    void validatesLoginBeforeCallingTheService() throws Exception {
        // Exercise validates login before calling the service and check the expected outcome.
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }

    @Test
    void returnsPatientsToASignedInUser() throws Exception {
        // Check that the code returns patients to a signed in user.
        var credentials = "{\"name\":\"Mira\",\"email\":\"mira-api@example.test\",\"password\":\"example-pass\"}";
        mvc.perform(post("/api/auth/register").contentType("application/json").content(credentials)).andExpect(status().isCreated());
        String response = mvc.perform(post("/api/auth/login").contentType("application/json").content(credentials))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = com.jayway.jsonpath.JsonPath.read(response, "$.token");
        mvc.perform(get("/api/patients").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }
}
