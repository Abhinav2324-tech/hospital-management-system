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
        entityManager.persist(user);
        entityManager.flush();
        return user;
    }

            private User user(String email) {
                var user = new User();
                user.setName("Mira");
                user.setEmail(email);
                user.setPassword("test-fixture-hash");
                return user;
            }

    @Test
    void assignsUserRoleByDefault() throws Exception {
        assertEquals(Role.USER, user("mira@example.test").getRole());
    }

    @Test
    void storesAnAdminRoleByName() throws Exception {
        var user = user("admin@example.test");
        user.setRole(Role.ADMIN);
        save(user);
        assertEquals("ADMIN", entityManager.createNativeQuery("SELECT role FROM users WHERE id = :id").setParameter("id", user.getId()).getSingleResult());
    }

    @Test
    void generatesDifferentIdsForDifferentUsers() throws Exception {
        assertNotEquals(save(user("one@example.test")).getId(), save(user("two@example.test")).getId());
    }

    @Test
    void rejectsDuplicateEmailAddresses() throws Exception {
        save(user("mira@example.test"));
        assertThrows(jakarta.persistence.PersistenceException.class, () -> save(user("mira@example.test")));
    }

    @Test
    void roundTripsEmailAndStoredPassword() throws Exception {
        var id = save(user("mira@example.test")).getId();
        entityManager.clear();
        var saved = entityManager.find(User.class, id);
        assertEquals("mira@example.test", saved.getEmail());
        assertEquals("test-fixture-hash", saved.getPassword());
    }
}
