/*
 * Checks the application resource configuration used by this Spring Boot use
 * case.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class ApplicationResourceTests {

    private Properties properties() throws IOException {
        // Exercise properties and check the expected outcome.
        var properties = new Properties();
        try (var input = getClass().getResourceAsStream("/application.properties")) {
            properties.load(input);
        }
        return properties;
    }

    @Test
    void packagesApplicationProperties() throws Exception {
        // Exercise packages application properties and check the expected outcome.
        try (var input = HospitalManagementSystemApplication.class.getResourceAsStream("/application.properties")) {
            assertNotNull(input);
        }
    }

    @Test
    void declaresTheExpectedApplicationName() throws Exception {
        // Exercise declares the expected application name and check the expected outcome.
        assertEquals("hospital-management-system", properties().getProperty("spring.application.name"));
    }

    @Test
    void canLoadTheApplicationClassFromItsPackage() throws Exception {
        // Exercise can load the application class from its package and check the expected outcome.
        assertSame(HospitalManagementSystemApplication.class, Class.forName(HospitalManagementSystemApplication.class.getName()));
    }

    @Test
    void declaresAVoidStaticMainMethod() throws Exception {
        // Exercise declares a void static main method and check the expected outcome.
        var main = HospitalManagementSystemApplication.class.getMethod("main", String[].class);
        assertEquals(void.class, main.getReturnType());
        assertTrue(java.lang.reflect.Modifier.isStatic(main.getModifiers()));
    }

    @Test
    void doesNotOverrideSpringBootServletMode() throws Exception {
        // Exercise does not override spring boot servlet mode and check the expected outcome.
        assertNull(properties().getProperty("spring.main.web-application-type"));
    }
}
