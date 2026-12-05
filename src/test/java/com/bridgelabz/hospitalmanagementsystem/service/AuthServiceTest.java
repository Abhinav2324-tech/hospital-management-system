/*
 * Checks account registration and credential validation.
 */
package com.bridgelabz.hospitalmanagementsystem.service;

import com.bridgelabz.hospitalmanagementsystem.config.JwtService;
import com.bridgelabz.hospitalmanagementsystem.dto.AuthRequest;
import com.bridgelabz.hospitalmanagementsystem.entity.User;
import com.bridgelabz.hospitalmanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private final UserRepository users = mock(UserRepository.class);
    private final AuthService service = new AuthService(users, mock(JwtService.class));

    private static AuthRequest request(String name, String email, String password) {
        // Exercise credential handling through the same request DTO as the API.
        var request = new AuthRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    @Test
    void normalizesEmailAndStoresAnEncodedPassword() {
        // Capture the stored account without connecting to a real identity store.
        service.registerUser(request(" Mira ", "MIRA@example.test", "example-123"));
        var saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("mira@example.test", saved.getValue().getEmail());
        assertEquals("Mira", saved.getValue().getName());
        assertTrue(new BCryptPasswordEncoder().matches("example-123", saved.getValue().getPassword()));
    }

    @Test
    void rejectsAnEmptyRegistrationName() {
        // Check validation runs before querying or writing accounts.
        var error = assertThrows(ResponseStatusException.class, () -> service.registerUser(request(" ", "mira@example.test", "example-123")));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(users);
    }

    @Test
    void rejectsDuplicateEmail() {
        // Return a conflict for the normalized email and avoid a second write.
        when(users.existsByEmail("mira@example.test")).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () -> service.registerUser(request("Mira", "MIRA@example.test", "example-123")));
        assertEquals(409, error.getStatusCode().value());
        verify(users, never()).save(any());
    }

    @Test
    void rejectsAnUnknownAccount() {
        // An unregistered email and valid-length password still fail authentication.
        when(users.findByEmail("mira@example.test")).thenReturn(java.util.Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.authenticate(request(null, "mira@example.test", "example-123")));
        assertEquals(401, error.getStatusCode().value());
    }

    @Test
    void authenticatesARegisteredAccount() {
        // Supply a matching test hash and verify the resulting identity.
        var account = new User();
        account.setEmail("mira@example.test");
        account.setPassword(new BCryptPasswordEncoder().encode("example-123"));
        when(users.findByEmail("mira@example.test")).thenReturn(java.util.Optional.of(account));
        assertEquals("mira@example.test", service.authenticate(request(null, "MIRA@example.test", "example-123")));
    }
}
