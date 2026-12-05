/*
 * Checks access rules through the configured Security filter chain.
 */
package com.bridgelabz.hospitalmanagementsystem.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    FilterChainProxy filters;

    private int dispatch(String method, String path) {
        // Return 204 only when the security chain lets the request reach its destination.
        var request = new MockHttpServletRequest(method, path);
        request.setServletPath(path);
        var response = new MockHttpServletResponse();
        assertDoesNotThrow(() -> filters.doFilter(request, response,
                (incoming, outgoing) -> ((jakarta.servlet.http.HttpServletResponse) outgoing).setStatus(204)));
        return response.getStatus();
    }

    @Test
    void permitsUnauthenticatedRegistration() {
        // A public registration POST must reach the destination.
        assertEquals(204, dispatch("POST", "/api/auth/register"));
    }

    @Test
    void permitsUnauthenticatedLogin() {
        // A public login POST must be allowed without a token.
        assertEquals(204, dispatch("POST", "/api/auth/login"));
    }

    @Test
    void requiresAuthenticationToListPatients() {
        // The list route must reject a request without credentials.
        assertEquals(401, dispatch("GET", "/api/patients"));
    }

    @Test
    void requiresAuthenticationToModifyAPatient() {
        // An attempted patient update must be blocked for an anonymous request.
        assertEquals(401, dispatch("PUT", "/api/patients/3"));
    }

    @Test
    void deniesUnlistedRoutes() {
        // The default rule must deny an unlisted path.
        assertEquals(401, dispatch("GET", "/not-public"));
    }
}
