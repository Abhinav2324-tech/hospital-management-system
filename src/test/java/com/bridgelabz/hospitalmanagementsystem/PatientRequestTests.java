package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.dto.PatientDto;
import org.junit.jupiter.api.Test;

class PatientRequestTests {

    private PatientDto request() {
        return new PatientDto(null, "Mira", 24, "Female", "Flu", "Pune", "0123456789");
    }

                @org.junit.jupiter.api.AfterEach
                void closeValidator() {
                    factory.close();
                }

                private final jakarta.validation.ValidatorFactory factory =
                        jakarta.validation.Validation.buildDefaultValidatorFactory();
                private final jakarta.validation.Validator validator = factory.getValidator();

    @Test
    void acceptsACompleteRequest() throws Exception {
        assertTrue(validator.validate(request()).isEmpty());
    }

    @Test
    void rejectsBlankNames() throws Exception {
        var request = request();
        request.setName(" ");
        assertFalse(validator.validateProperty(request, "name").isEmpty());
    }

    @Test
    void rejectsNegativeAge() throws Exception {
        var request = request();
        request.setAge(-1);
        assertFalse(validator.validateProperty(request, "age").isEmpty());
    }

    @Test
    void acceptsAgeZero() throws Exception {
        var request = request();
        request.setAge(0);
        assertTrue(validator.validateProperty(request, "age").isEmpty());
    }

    @Test
    void rejectsAPhoneValueThatExceedsTheLimit() throws Exception {
        var request = request();
        request.setPhoneNumber("1".repeat(256));
        assertFalse(validator.validateProperty(request, "phoneNumber").isEmpty());
    }
}
