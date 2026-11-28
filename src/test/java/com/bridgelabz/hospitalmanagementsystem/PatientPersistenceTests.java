package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.entity.Patient;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class PatientPersistenceTests {

    @Test
    void removeAndReload() {
        var patient = save(patient("Mira"));
        entityManager.remove(patient);
        entityManager.flush();
        entityManager.clear();
        assertNull(entityManager.find(Patient.class, patient.getId()));
    }

    @Autowired
    EntityManager entityManager;

    private Patient save(Patient patient) {
        entityManager.persist(patient);
        entityManager.flush();
        return patient;
    }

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

    @Test
    void generatesAnIdForANewPatient() throws Exception {
        assertNotNull(save(patient("Mira")).getId());
    }

    @Test
    void preservesTheDemographicFields() throws Exception {
        var id = save(patient("Mira")).getId();
        entityManager.clear();
        var saved = entityManager.find(Patient.class, id);
        assertEquals("Mira", saved.getName());
        assertEquals(24, saved.getAge());
        assertEquals("Female", saved.getGender());
    }

    @Test
    void preservesDiseaseAndContactDetails() throws Exception {
        var id = save(patient("Mira")).getId();
        entityManager.clear();
        var saved = entityManager.find(Patient.class, id);
        assertEquals("Flu", saved.getDisease());
        assertEquals("Pune", saved.getAddress());
        assertEquals("0123456789", saved.getPhoneNumber());
    }

    @Test
    void updatesTrackedPatientRecords() throws Exception {
        var patient = save(patient("Mira"));
        patient.setDisease("Recovered");
        entityManager.flush();
        entityManager.clear();
        assertEquals("Recovered", entityManager.find(Patient.class, patient.getId()).getDisease());
    }

    @Test
    void rejectsNullNames() throws Exception {
        var patient = patient("Mira");
        patient.setName(null);
        assertThrows(jakarta.persistence.PersistenceException.class, () -> save(patient));
    }
}
