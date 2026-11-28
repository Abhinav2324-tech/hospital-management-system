package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.dto.AuthRequest;
import org.junit.jupiter.api.Test;

class AuthRequestTests {

    private AuthRequest request() {
        var request = new AuthRequest();
        request.setEmail("mira@example.test");
        request.setPassword("example-pass");
        return request;
    }

                @org.junit.jupiter.api.AfterEach
                void closeValidator() {
                    factory.close();
                }

                private final jakarta.validation.ValidatorFactory factory =
                        jakarta.validation.Validation.buildDefaultValidatorFactory();
                private final jakarta.validation.Validator validator = factory.getValidator();

    @Test
    void acceptsLoginWithoutAName() throws Exception {
        assertTrue(validator.validate(request()).isEmpty());
    }

    @Test
    void rejectsMalformedEmail() throws Exception {
        var request = request();
        request.setEmail("invalid-email");
        assertFalse(validator.validateProperty(request, "email").isEmpty());
    }

    @Test
    void requiresEmail() throws Exception {
        var request = request();
        request.setEmail(null);
        assertFalse(validator.validateProperty(request, "email").isEmpty());
    }

    @Test
    void rejectsPasswordsShorterThanEightCharacters() throws Exception {
        var request = request();
        request.setPassword("1234567");
        assertFalse(validator.validateProperty(request, "password").isEmpty());
    }

    @Test
    void rejectsPasswordsLongerThanSeventyTwoCharacters() throws Exception {
        var request = request();
        request.setPassword("1".repeat(73));
        assertFalse(validator.validateProperty(request, "password").isEmpty());
    }
}
