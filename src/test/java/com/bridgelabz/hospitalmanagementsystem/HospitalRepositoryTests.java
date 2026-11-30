/*
 * Checks persistence and lookup of hospital records through the repository
 * interfaces.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.entity.Patient;
import com.bridgelabz.hospitalmanagementsystem.entity.User;
import com.bridgelabz.hospitalmanagementsystem.repository.PatientRepository;
import com.bridgelabz.hospitalmanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class HospitalRepositoryTests {

    @Autowired
    UserRepository users;

    @Autowired
    PatientRepository patients;

            private Patient patient(String name) {
                // Exercise patient and check the expected outcome.
                var patient = new Patient();
                patient.setName(name);
                patient.setAge(24);
                patient.setGender("Female");
                patient.setDisease("Flu");
                patient.setAddress("Pune");
                patient.setPhoneNumber("0123456789");
                return patient;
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
    void findsExistingUsersByEmail() throws Exception {
        // Exercise finds existing users by email and check the expected outcome.
        var saved = users.saveAndFlush(user("one@example.test"));
        assertEquals(saved.getId(), users.findByEmail("one@example.test").orElseThrow().getId());
    }

    @Test
    void returnsEmptyForUnknownUsers() throws Exception {
        // Check that the code returns empty for unknown users.
        assertTrue(users.findByEmail("missing@example.test").isEmpty());
    }

    @Test
    void distinguishesRegisteredAndUnregisteredEmails() throws Exception {
        // Exercise distinguishes registered and unregistered emails and check the expected outcome.
        users.saveAndFlush(user("one@example.test"));
        assertTrue(users.existsByEmail("one@example.test"));
        assertFalse(users.existsByEmail("two@example.test"));
    }

    @Test
    void listsBothPersistedPatients() throws Exception {
        // Exercise lists both persisted patients and check the expected outcome.
        var first = patients.saveAndFlush(patient("Mira"));
        // Persist the record so later requests can read the change.
        var second = patients.saveAndFlush(patient("Ravi"));
        // Collect the processed values into the list returned by this operation.
        assertTrue(patients.findAllById(java.util.List.of(first.getId(), second.getId())).stream().map(Patient::getName).collect(java.util.stream.Collectors.toSet()).containsAll(java.util.Set.of("Mira", "Ravi")));
    }

    @Test
    void removesADeletedPatientFromLookup() throws Exception {
        // Exercise removes a deleted patient from lookup and check the expected outcome.
        var saved = patients.saveAndFlush(patient("Mira"));
        // Remove the selected record from storage.
        patients.deleteById(saved.getId());
        patients.flush();
        assertTrue(patients.findById(saved.getId()).isEmpty());
    }
}
