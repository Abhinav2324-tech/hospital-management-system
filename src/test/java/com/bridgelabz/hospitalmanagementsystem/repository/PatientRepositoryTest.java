/*
 * Exercises the patient repository through an isolated database transaction.
 */
package com.bridgelabz.hospitalmanagementsystem.repository;

import com.bridgelabz.hospitalmanagementsystem.entity.Patient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class PatientRepositoryTest {

    @Autowired
    PatientRepository repository;

    private Patient save(String name) {
        // Fill the constrained fields before persisting a patient.
        var patient = new Patient();
        patient.setName(name);
        patient.setAge(24);
        patient.setGender("Female");
        patient.setDisease("Flu");
        patient.setAddress("Pune");
        patient.setPhoneNumber("0123456789");
        return repository.saveAndFlush(patient);
    }

    @Test
    void listsBothPersistedPatients() {
        // Fetch two separate records by their generated IDs.
        var first = save("Mira");
        var second = save("Ravi");
        assertEquals(2, repository.findAllById(java.util.List.of(first.getId(), second.getId())).size());
    }

    @Test
    void removesADeletedPatientFromLookup() {
        // Delete and flush before performing a lookup of the same ID.
        var saved = save("Mira");
        repository.delete(saved);
        repository.flush();
        assertTrue(repository.findById(saved.getId()).isEmpty());
    }

    @Test
    void returnsAnAbsentId() {
        // An unknown generated ID should have an empty lookup result.
        assertTrue(repository.findById(-1L).isEmpty());
    }

    @Test
    void retainsChangedPatientDetails() {
        // Persist a changed disease and read it through the repository.
        var saved = save("Mira");
        saved.setDisease("Recovered");
        repository.saveAndFlush(saved);
        assertEquals("Recovered", repository.findById(saved.getId()).orElseThrow().getDisease());
    }

    @Test
    void assignsDistinctIdentitiesToTwoPatients() {
        // Persist duplicate names and verify the identity fields still differ.
        assertNotEquals(save("Mira").getId(), save("Mira").getId());
    }
}
