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
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void returnsNotFoundForUnmappedRoutes() throws Exception {
        mvc.perform(get("/no-such-application-route")).andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForUnmappedStaticResources() throws Exception {
        mvc.perform(get("/no-such-test-file.css")).andExpect(status().isNotFound());
    }

    @Test
    void usesServerErrorForUnclassifiedError() throws Exception {
        mvc.perform(get("/error").accept("application/json")).andExpect(status().isInternalServerError());
    }

    @Test
    void reportsStatusFromTheServletErrorDispatch() throws Exception {
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 403).accept("application/json"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void omitsInternalExceptionDetailsFromPublicErrors() throws Exception {
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 500)
                .requestAttr("jakarta.servlet.error.message", "internal database detail").accept("application/json"))
            .andExpect(jsonPath("$.trace").doesNotExist()).andExpect(jsonPath("$.exception").doesNotExist());
    }
}
