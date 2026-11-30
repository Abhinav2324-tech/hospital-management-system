/*
 * Checks that the hospital management system application starts with its
 * expected configuration.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class HospitalManagementSystemApplicationTests {

    @Autowired
    ApplicationContext context;

    @Autowired
    Environment environment;

    @Test
    void loadsTheApplicationConfiguration() throws Exception {
        // Check that the code loads the application configuration.
        assertNotNull(context.getBean(HospitalManagementSystemApplication.class));
    }

    @Test
    void declaresSpringBootApplication() throws Exception {
        // Exercise declares spring boot application and check the expected outcome.
        assertTrue(HospitalManagementSystemApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    void usesTheApplicationName() throws Exception {
        // Check that the code uses the application name.
        assertEquals("hospital-management-system", environment.getProperty("spring.application.name"));
    }

    @Test
    void startsWithTheServletContext() throws Exception {
        // Exercise starts with the servlet context and check the expected outcome.
        assertInstanceOf(WebApplicationContext.class, context);
    }

    @Test
    void usesTheIsolatedTestProfile() throws Exception {
        // Check that the code uses the isolated test profile.
        assertTrue(environment.matchesProfiles("test"));
    }
}
