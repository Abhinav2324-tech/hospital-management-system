/*
 * Tests JWT behavior by checking that the service returns the expected
 * results for its supported operations.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.hospitalmanagementsystem.config.JwtService;
import io.jsonwebtoken.JwtException;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtServiceTests {

    private final JwtService service = new JwtService(key(1), 60000);

    private static String key(int seed) {
        // Exercise key and check the expected outcome.
        byte[] bytes = new byte[32];
        new java.util.Random(seed).nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    @Test
    void roundTripsTheAccountEmail() throws Exception {
        // Exercise round trips the account email and check the expected outcome.
        assertEquals("mira@example.test", service.extractUsername(service.generateToken("mira@example.test")));
    }

    @Test
    void keepsDifferentAccountSubjectsDistinct() throws Exception {
        // Check that the code keeps different account subjects distinct.
        assertEquals("one@example.test", service.extractUsername(service.generateToken("one@example.test")));
        assertEquals("two@example.test", service.extractUsername(service.generateToken("two@example.test")));
    }

    @Test
    void rejectsUnstructuredTokenInput() throws Exception {
        // Check that the code rejects unstructured token input.
        assertThrows(JwtException.class, () -> service.extractUsername("invalid-token"));
    }

    @Test
    void rejectsAnExpiredToken() throws Exception {
        // Check that the code rejects an expired token.
        var expired = new JwtService(key(1), -60000);
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> service.extractUsername(expired.generateToken("mira@example.test")));
    }

    @Test
    void rejectsTokensFromASeparateSigningKey() throws Exception {
        // Check that the code rejects tokens from a separate signing key.
        var other = new JwtService(key(2), 60000);
        assertThrows(JwtException.class, () -> service.extractUsername(other.generateToken("mira@example.test")));
    }
}
