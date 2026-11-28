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
                var user = new User();
                user.setName("Mira");
                user.setEmail(email);
                user.setPassword("test-fixture-hash");
                return user;
            }

    @Test
    void findsExistingUsersByEmail() throws Exception {
        var saved = users.saveAndFlush(user("one@example.test"));
        assertEquals(saved.getId(), users.findByEmail("one@example.test").orElseThrow().getId());
    }

    @Test
    void returnsEmptyForUnknownUsers() throws Exception {
        assertTrue(users.findByEmail("missing@example.test").isEmpty());
    }

    @Test
    void distinguishesRegisteredAndUnregisteredEmails() throws Exception {
        users.saveAndFlush(user("one@example.test"));
        assertTrue(users.existsByEmail("one@example.test"));
        assertFalse(users.existsByEmail("two@example.test"));
    }

    @Test
    void listsBothPersistedPatients() throws Exception {
        var first = patients.saveAndFlush(patient("Mira"));
        var second = patients.saveAndFlush(patient("Ravi"));
        assertTrue(patients.findAllById(java.util.List.of(first.getId(), second.getId())).stream().map(Patient::getName).collect(java.util.stream.Collectors.toSet()).containsAll(java.util.Set.of("Mira", "Ravi")));
    }

    @Test
    void removesADeletedPatientFromLookup() throws Exception {
        var saved = patients.saveAndFlush(patient("Mira"));
        patients.deleteById(saved.getId());
        patients.flush();
        assertTrue(patients.findById(saved.getId()).isEmpty());
    }
}
