/*
 * Exercises user persistence behavior and checks the expected results for
 * the cases in this use case.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.entity.Role;
import com.bridgelabz.hospitalmanagementsystem.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class UserPersistenceTests {

    @Autowired
    EntityManager entityManager;

    private User save(User user) {
        // Exercise save and check the expected outcome.
        entityManager.persist(user);
        entityManager.flush();
        return user;
    }

            private User user(String email) {
                // Exercise user and check the expected outcome.
                var user = new User();
                user.setName("Mira");
                user.setEmail(email);
                user.setPassword("test-fixture-hash");
                return user;
            }

    @Test
    void assignsUserRoleByDefault() throws Exception {
        // Exercise assigns user role by default and check the expected outcome.
        assertEquals(Role.USER, user("mira@example.test").getRole());
    }

    @Test
    void storesAnAdminRoleByName() throws Exception {
        // Exercise stores an admin role by name and check the expected outcome.
        var user = user("admin@example.test");
        user.setRole(Role.ADMIN);
        save(user);
        assertEquals("ADMIN", entityManager.createNativeQuery("SELECT role FROM users WHERE id = :id").setParameter("id", user.getId()).getSingleResult());
    }

    @Test
    void generatesDifferentIdsForDifferentUsers() throws Exception {
        // Exercise generates different IDs for different users and check the expected outcome.
        assertNotEquals(save(user("one@example.test")).getId(), save(user("two@example.test")).getId());
    }

    @Test
    void rejectsDuplicateEmailAddresses() throws Exception {
        // Check that the code rejects duplicate email addresses.
        save(user("mira@example.test"));
        assertThrows(jakarta.persistence.PersistenceException.class, () -> save(user("mira@example.test")));
    }

    @Test
    void roundTripsEmailAndStoredPassword() throws Exception {
        // Exercise round trips email and stored password and check the expected outcome.
        var id = save(user("mira@example.test")).getId();
        entityManager.clear();
        var saved = entityManager.find(User.class, id);
        assertEquals("mira@example.test", saved.getEmail());
        assertEquals("test-fixture-hash", saved.getPassword());
    }
}
