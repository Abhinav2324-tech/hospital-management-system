/*
 * Checks authentication routes and their response mapping.
 */
package com.bridgelabz.hospitalmanagementsystem.controller;

import com.bridgelabz.hospitalmanagementsystem.dto.AuthRequest;
import com.bridgelabz.hospitalmanagementsystem.dto.AuthResponse;
import com.bridgelabz.hospitalmanagementsystem.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private final AuthService service = mock(AuthService.class);
    private final AuthController controller = new AuthController(service);
    private final org.springframework.test.web.servlet.MockMvc mvc =
            MockMvcBuilders.standaloneSetup(controller).build();

    @Test
    void returnsACreatedStatusAfterRegistration() {
        // Check that the controller acknowledges a completed registration.
        var request = new AuthRequest();
        assertEquals(201, controller.register(request).getStatusCode().value());
        verify(service).registerUser(request);
    }

    @Test
    void returnsTheRegistrationMessage() {
        // Read the API message from the registration response body.
        assertEquals("User registered successfully", controller.register(new AuthRequest()).getBody().get("message"));
    }

    @Test
    void returnsTheServiceLoginResponse() {
        // Pass through the response returned by the authentication service.
        var request = new AuthRequest();
        var response = new AuthResponse("fixture", "Success");
        when(service.loginUser(request)).thenReturn(response);
        assertSame(response, controller.login(request).getBody());
    }

    @Test
    void validatesRegistrationBeforeCallingTheService() {
        // Reject invalid JSON fields at the MVC boundary.
        assertDoesNotThrow(() -> mvc.perform(post("/api/auth/register").contentType("application/json").content("{}")).andExpect(status().isBadRequest()));
        verifyNoInteractions(service);
    }

    @Test
    void validatesLoginBeforeCallingTheService() {
        // Reject an invalid login body before credential verification.
        assertDoesNotThrow(() -> mvc.perform(post("/api/auth/login").contentType("application/json").content("{}")).andExpect(status().isBadRequest()));
        verifyNoInteractions(service);
    }
}
