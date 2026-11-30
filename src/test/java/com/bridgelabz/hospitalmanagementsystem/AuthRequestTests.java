/*
 * Exercises auth request behavior and checks the expected results for the
 * cases in this use case.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.dto.AuthRequest;
import org.junit.jupiter.api.Test;

class AuthRequestTests {

    private AuthRequest request() {
        // Exercise request and check the expected outcome.
        var request = new AuthRequest();
        request.setEmail("mira@example.test");
        request.setPassword("example-pass");
        return request;
    }

                @org.junit.jupiter.api.AfterEach
                void closeValidator() {
                    // Exercise close validator and check the expected outcome.
                    factory.close();
                }

                private final jakarta.validation.ValidatorFactory factory =
                        jakarta.validation.Validation.buildDefaultValidatorFactory();
                private final jakarta.validation.Validator validator = factory.getValidator();

    @Test
    void acceptsLoginWithoutAName() throws Exception {
        // Check that the code accepts login without a name.
        assertTrue(validator.validate(request()).isEmpty());
    }

    @Test
    void rejectsMalformedEmail() throws Exception {
        // Check that the code rejects malformed email.
        var request = request();
        request.setEmail("invalid-email");
        assertFalse(validator.validateProperty(request, "email").isEmpty());
    }

    @Test
    void requiresEmail() throws Exception {
        // Exercise requires email and check the expected outcome.
        var request = request();
        request.setEmail(null);
        assertFalse(validator.validateProperty(request, "email").isEmpty());
    }

    @Test
    void rejectsPasswordsShorterThanEightCharacters() throws Exception {
        // Check that the code rejects passwords shorter than eight characters.
        var request = request();
        request.setPassword("1234567");
        assertFalse(validator.validateProperty(request, "password").isEmpty());
    }

    @Test
    void rejectsPasswordsLongerThanSeventyTwoCharacters() throws Exception {
        // Check that the code rejects passwords longer than seventy two characters.
        var request = request();
        request.setPassword("1".repeat(73));
        assertFalse(validator.validateProperty(request, "password").isEmpty());
    }
}
