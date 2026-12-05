/*
 * Checks startup, bundled settings, MVC infrastructure, error responses, and test database wiring.
 */
package com.bridgelabz.hospitalmanagementsystem;

import java.io.IOException;
import java.util.Properties;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.servlet.mvc.support.DefaultHandlerExceptionResolver;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class HospitalManagementSystemApplicationTest {

    @Autowired
    WebApplicationContext context;

    @Autowired
    org.springframework.core.env.Environment environment;

    @Autowired
    DataSource source;

    private MockMvc mvc;

    @org.junit.jupiter.api.BeforeEach
    void buildMvc() {
        // Use the real MVC context for servlet error-dispatch checks.
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private java.util.Properties properties() throws java.io.IOException {
        // Read the packaged defaults separately from the active profile.
        var result = new java.util.Properties();
        try (var input = getClass().getResourceAsStream("/application.properties")) {
            result.load(input);
        }
        return result;
    }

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

    @Test
    void packagesApplicationProperties() throws Exception {
        // Open the classpath resource that supplies the application defaults.
        try (var input = HospitalManagementSystemApplication.class.getResourceAsStream("/application.properties")) {
            assertNotNull(input);
        }
    }

    @Test
    void declaresTheExpectedApplicationName() throws Exception {
        // Check the packaged application name before any test overrides are applied.
        assertEquals("hospital-management-system", properties().getProperty("spring.application.name"));
    }

    @Test
    void canLoadTheApplicationClassFromItsPackage() throws Exception {
        // Resolve the class by its qualified name to check the package entry point.
        assertSame(HospitalManagementSystemApplication.class, Class.forName(HospitalManagementSystemApplication.class.getName()));
    }

    @Test
    void declaresAVoidStaticMainMethod() throws Exception {
        // Use reflection to check the main method has a JVM-compatible signature.
        var main = HospitalManagementSystemApplication.class.getMethod("main", String[].class);
        assertEquals(void.class, main.getReturnType());
        assertTrue(java.lang.reflect.Modifier.isStatic(main.getModifiers()));
    }

    @Test
    void doesNotOverrideSpringBootServletMode() throws Exception {
        // Check that the packaged settings leave the Spring web mode at its default.
        assertNull(properties().getProperty("spring.main.web-application-type"));
    }

    @Test
    void returnsNotFoundForUnmappedRoutes() throws Exception {
        // Request a path with no registered handler and expect HTTP 404.
        mvc.perform(get("/no-such-application-route")).andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForUnmappedStaticResources() throws Exception {
        // Request an absent static asset and expect HTTP 404.
        mvc.perform(get("/no-such-test-file.css")).andExpect(status().isNotFound());
    }

    @Test
    void usesServerErrorForUnclassifiedError() throws Exception {
        // Reach the error endpoint without a status override and expect the default HTTP 500.
        mvc.perform(get("/error").accept("application/json")).andExpect(status().isInternalServerError());
    }

    @Test
    void reportsStatusFromTheServletErrorDispatch() throws Exception {
        // Supply the servlet error status and check that both the HTTP status and body report it.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 403).accept("application/json"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void omitsInternalExceptionDetailsFromPublicErrors() throws Exception {
        // Simulate an internal failure and check the public response omits exception internals.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 500)
                .requestAttr("jakarta.servlet.error.message", "internal database detail").accept("application/json"))
            .andExpect(jsonPath("$.trace").doesNotExist()).andExpect(jsonPath("$.exception").doesNotExist());
    }

    @Test
    void configuresAnnotatedRequestMapping() throws Exception {
        // Confirm Spring has registered the handler mapping used by annotated controllers.
        assertNotNull(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class));
    }

    @Test
    void installsTheHandlerAdapter() throws Exception {
        // Check that the MVC adapter supports a handler registered by the application.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).supports(context.getBean(RequestMappingHandlerMapping.class).getHandlerMethods().values().iterator().next()));
    }

    @Test
    void canWritePlainTextResponses() throws Exception {
        // Find a converter that can write the plain-text response used by the early controller.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter instanceof StringHttpMessageConverter && converter.canWrite(String.class, MediaType.TEXT_PLAIN)));
    }

    @Test
    void canWriteJsonResponses() throws Exception {
        // Find a converter that can write structured JSON responses.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter.canWrite(java.util.Map.class, MediaType.APPLICATION_JSON)));
    }

    @Test
    void registersDefaultMvcExceptionResolver() throws Exception {
        // Check the MVC resolver chain handles framework request errors.
        var resolver = (org.springframework.web.servlet.handler.HandlerExceptionResolverComposite) context.getBean("handlerExceptionResolver");
        assertTrue(resolver.getExceptionResolvers().stream().anyMatch(DefaultHandlerExceptionResolver.class::isInstance));
    }

    @Test
    void connectsToTheEmbeddedDatabase() throws Exception {
        // Open a test connection and verify the database engine is H2.
        try (var connection = source.getConnection()) {
            assertEquals("H2", connection.getMetaData().getDatabaseProductName());
        }
    }

    @Test
    void usesAnInMemoryDatabase() throws Exception {
        // Inspect the JDBC URL to confirm the suite uses an in-memory database.
        try (var connection = source.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
        }
    }

    @Test
    void executesAQueryThroughThePool() throws Exception {
        // Execute a deterministic query to verify the test connection can return a result.
        try (var connection = source.getConnection(); var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT 42")) {
            assertTrue(rows.next());
            assertEquals(42, rows.getInt(1));
            assertFalse(rows.next());
        }
    }

    @Test
    void supportsTransactions() throws Exception {
        // Disable autocommit and roll back a test transaction.
        try (var connection = source.getConnection()) {
            assertTrue(connection.getMetaData().supportsTransactions());
            connection.setAutoCommit(false);
            assertFalse(connection.getAutoCommit());
            connection.rollback();
        }
    }

    @Test
    void returnsClosedConnectionsToThePool() throws Exception {
        // Close one connection and check that another valid connection remains available.
        var connection = source.getConnection();
        connection.close();
        assertTrue(connection.isClosed());
        // Keep the database resources scoped to this operation so they close when it finishes.
        try (var replacement = source.getConnection()) {
            assertTrue(replacement.isValid(1));
        }
    }
}
