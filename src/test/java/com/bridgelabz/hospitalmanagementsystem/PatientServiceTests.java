/*
 * Tests patient behavior by checking that the service returns the expected
 * results for its supported operations.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.dto.PatientDto;
import com.bridgelabz.hospitalmanagementsystem.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class PatientServiceTests {

    @Autowired
    PatientService service;

    private PatientDto request(String name) {
        // Exercise request and check the expected outcome.
        return new PatientDto(null, name, 24, "Female", "Flu", "Pune", "0123456789");
    }

    @Test
    void createsAndReadsPatients() throws Exception {
        // Check that the code creates and reads patients.
        var saved = service.createPatient(request("Mira"));
        assertEquals("Mira", service.getPatientById(saved.getId()).getName());
    }

    @Test
    void listsPersistedRecords() throws Exception {
        // Exercise lists persisted records and check the expected outcome.
        var saved = service.createPatient(request("Mira"));
        assertTrue(service.getAllPatients().stream().anyMatch(item -> saved.getId().equals(item.getId())));
    }

    @Test
    void updatesDetailsWithoutChangingTheId() throws Exception {
        // Check that the code updates details without changing the ID.
        var saved = service.createPatient(request("Mira"));
        var updated = service.updatePatient(saved.getId(), request("Ravi"));
        assertEquals(saved.getId(), updated.getId());
        assertEquals("Ravi", service.getPatientById(saved.getId()).getName());
    }

    @Test
    void deletesPersistedRecords() throws Exception {
        // Check that the code deletes persisted records.
        var saved = service.createPatient(request("Mira"));
        service.deletePatient(saved.getId());
        assertThrows(ResponseStatusException.class, () -> service.getPatientById(saved.getId()));
    }

    @Test
    void returnsNotFoundForUnknownIds() throws Exception {
        // Check that the code returns not found for unknown IDs.
        var error = assertThrows(ResponseStatusException.class, () -> service.getPatientById(-1L));
        assertEquals(404, error.getStatusCode().value());
    }
}
