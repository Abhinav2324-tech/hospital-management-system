/*
 * Checks the login result and its JSON representation.
 */
package com.bridgelabz.hospitalmanagementsystem.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class AuthResponseTest {

    @Test
    void returnsTheSuppliedToken() {
        // Read the token returned by the response object.
        assertEquals("fixture-token", new AuthResponse("fixture-token", "Success").getToken());
    }

    @Test
    void returnsTheSuppliedMessage() {
        // Verify the message remains independent of the token.
        assertEquals("Success", new AuthResponse("fixture-token", "Success").getMessage());
    }

    @Test
    void retainsAnAbsentToken() {
        // Check how the DTO represents an absent token before serialization.
        assertNull(new AuthResponse(null, "None").getToken());
    }

    @Test
    void writesTheTokenAsAJsonField() {
        // Serialize the response and check the API field name for the token.
        var mapper = JsonMapper.builder().build();
        var json = mapper.readTree(mapper.writeValueAsString(new AuthResponse("fixture-token", "Success")));
        assertEquals("fixture-token", json.get("token").asText());
    }

    @Test
    void writesTheMessageWithoutLosingPunctuation() {
        // Round-trip a message with punctuation through the JSON tree.
        var mapper = JsonMapper.builder().build();
        var json = mapper.readTree(mapper.writeValueAsString(new AuthResponse("fixture-token", "Welcome, Mira!")));
        assertEquals("Welcome, Mira!", json.get("message").asText());
    }
}
