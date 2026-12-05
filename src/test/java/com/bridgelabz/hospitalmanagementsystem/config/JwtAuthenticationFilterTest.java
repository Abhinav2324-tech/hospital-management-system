/*
 * Checks how the request filter establishes or leaves authentication for test credentials.
 */
package com.bridgelabz.hospitalmanagementsystem.config;

import com.bridgelabz.hospitalmanagementsystem.entity.Role;
import com.bridgelabz.hospitalmanagementsystem.entity.User;
import com.bridgelabz.hospitalmanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private final JwtService tokens = mock(JwtService.class);
    private final UserRepository users = mock(UserRepository.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokens, users);

    private org.springframework.security.core.Authentication dispatch(String header) {
        // Observe authentication inside the next filter and clear test state afterwards.
        var request = new MockHttpServletRequest();
        if (header != null) {
            request.addHeader("Authorization", header);
        }
        var observed = new java.util.concurrent.atomic.AtomicReference<org.springframework.security.core.Authentication>();
        try {
            assertDoesNotThrow(() -> filter.doFilterInternal(request, new MockHttpServletResponse(),
                (incoming, outgoing) -> observed.set(SecurityContextHolder.getContext().getAuthentication())));
            return observed.get();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void account(Role role) {
        // Map one verified fixture token to a known account with the selected role.
        var user = new User();
        user.setEmail("mira@example.test");
        user.setRole(role);
        when(tokens.extractUsername("fixture")).thenReturn(user.getEmail());
        when(users.findByEmail(user.getEmail())).thenReturn(java.util.Optional.of(user));
    }

    @Test
    void continuesWithoutCredentials() {
        // A request without an Authorization header should remain anonymous.
        assertNull(dispatch(null));
        verifyNoInteractions(tokens, users);
    }

    @Test
    void ignoresANonBearerScheme() {
        // A Basic header must not be sent to the bearer token parser.
        assertNull(dispatch("Basic fixture"));
        verifyNoInteractions(tokens);
    }

    @Test
    void continuesWhenTokenValidationFails() {
        // A parser rejection should leave authentication empty for downstream handling.
        when(tokens.extractUsername("fixture")).thenThrow(new IllegalArgumentException("invalid"));
        assertNull(dispatch("Bearer fixture"));
        verifyNoInteractions(users);
    }

    @Test
    void establishesTheKnownUserIdentity() {
        // Read the authenticated identity that the filter passes downstream.
        account(Role.USER);
        var user = dispatch("Bearer fixture");
        assertTrue(user.isAuthenticated());
        assertEquals("mira@example.test", user.getName());
    }

    @Test
    void preservesTheAdminAuthority() {
        // Check that role information is mapped to a Spring authority.
        account(Role.ADMIN);
        var admin = dispatch("bearer fixture");
        assertTrue(admin.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN")));
    }
}
