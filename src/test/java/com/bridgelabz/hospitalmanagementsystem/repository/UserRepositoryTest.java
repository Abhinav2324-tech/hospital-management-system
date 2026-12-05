/*
 * Exercises the user repository through an isolated database transaction.
 */
package com.bridgelabz.hospitalmanagementsystem.repository;

import com.bridgelabz.hospitalmanagementsystem.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class UserRepositoryTest {

    @Autowired
    UserRepository repository;

    private User save(String email) {
        // Store a complete test account in the transaction-scoped database.
        var user = new User();
        user.setName("Mira");
        user.setEmail(email);
        user.setPassword("fixture-hash");
        return repository.saveAndFlush(user);
    }

    @Test
    void findsExistingUsersByEmail() {
        // Look up the persisted account by its exact email.
        var saved = save("one@example.test");
        assertEquals(saved.getId(), repository.findByEmail("one@example.test").orElseThrow().getId());
    }

    @Test
    void returnsEmptyForAnUnknownUser() {
        // Look up an email absent from the transaction.
        assertTrue(repository.findByEmail("missing@example.test").isEmpty());
    }

    @Test
    void distinguishesRegisteredAndUnregisteredAddresses() {
        // Check both outcomes of the existence query.
        save("one@example.test");
        assertTrue(repository.existsByEmail("one@example.test"));
        assertFalse(repository.existsByEmail("two@example.test"));
    }

    @Test
    void assignsAnIdWhenSaving() {
        // Flush the insert and check the generated primary key is available.
        assertNotNull(save("one@example.test").getId());
    }

    @Test
    void removesTheSelectedAccount() {
        // Delete one account and verify only the other one remains discoverable.
        var first = save("one@example.test");
        save("two@example.test");
        repository.delete(first);
        repository.flush();
        assertFalse(repository.existsByEmail("one@example.test"));
        assertTrue(repository.existsByEmail("two@example.test"));
    }
}
