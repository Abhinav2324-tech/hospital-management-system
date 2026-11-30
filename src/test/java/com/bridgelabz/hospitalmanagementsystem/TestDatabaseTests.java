/*
 * Checks that the test profile provides an isolated database for application
 * tests.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class TestDatabaseTests {

    @Autowired
    DataSource source;

    @Test
    void connectsToTheEmbeddedDatabase() throws Exception {
        // Exercise connects to the embedded database and check the expected outcome.
        try (var connection = source.getConnection()) {
            assertEquals("H2", connection.getMetaData().getDatabaseProductName());
        }
    }

    @Test
    void usesAnInMemoryDatabase() throws Exception {
        // Check that the code uses an in memory database.
        try (var connection = source.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
        }
    }

    @Test
    void executesAQueryThroughThePool() throws Exception {
        // Exercise executes a query through the pool and check the expected outcome.
        try (var connection = source.getConnection(); var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT 42")) {
            assertTrue(rows.next());
            assertEquals(42, rows.getInt(1));
            assertFalse(rows.next());
        }
    }

    @Test
    void supportsTransactions() throws Exception {
        // Check that the code supports transactions.
        try (var connection = source.getConnection()) {
            assertTrue(connection.getMetaData().supportsTransactions());
            connection.setAutoCommit(false);
            assertFalse(connection.getAutoCommit());
            connection.rollback();
        }
    }

    @Test
    void returnsClosedConnectionsToThePool() throws Exception {
        // Check that the code returns closed connections to the pool.
        var connection = source.getConnection();
        connection.close();
        assertTrue(connection.isClosed());
        // Keep the database resources scoped to this operation so they close when it finishes.
        try (var replacement = source.getConnection()) {
            assertTrue(replacement.isValid(1));
        }
    }
}
