/*
 * Checks the status and response returned by the web layer for unsupported
 * requests.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class ErrorResponseTests {

    @Autowired
    WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void buildMvc() {
        // Exercise build MVC and check the expected outcome.
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void returnsNotFoundForUnmappedRoutes() throws Exception {
        // Check that the code returns not found for unmapped routes.
        mvc.perform(get("/no-such-application-route")).andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForUnmappedStaticResources() throws Exception {
        // Check that the code returns not found for unmapped static resources.
        mvc.perform(get("/no-such-test-file.css")).andExpect(status().isNotFound());
    }

    @Test
    void usesServerErrorForUnclassifiedError() throws Exception {
        // Check that the code uses server error for unclassified error.
        mvc.perform(get("/error").accept("application/json")).andExpect(status().isInternalServerError());
    }

    @Test
    void reportsStatusFromTheServletErrorDispatch() throws Exception {
        // Exercise reports status from the servlet error dispatch and check the expected outcome.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 403).accept("application/json"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void omitsInternalExceptionDetailsFromPublicErrors() throws Exception {
        // Exercise omits internal exception details from public errors and check the expected outcome.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 500)
                .requestAttr("jakarta.servlet.error.message", "internal database detail").accept("application/json"))
            .andExpect(jsonPath("$.trace").doesNotExist()).andExpect(jsonPath("$.exception").doesNotExist());
    }
}
