/*
 * Checks the role names used by persistence and the security layer.
 */
package com.bridgelabz.hospitalmanagementsystem.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class RoleTest {

    @Test
    void defaultsNewUsersToTheUserRole() {
        // Check the role used before an administrator assigns privileges.
        assertEquals(Role.USER, new User().getRole());
    }

    @Test
    void retainsTheExplicitAdminAssignment() {
        // Set the administrative role and check it is not replaced with the default.
        var user = new User();
        user.setRole(Role.ADMIN);
        assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    void serializesTheAdminRoleByName() {
        // Verify the value exposed by a JSON role response is the public constant name.
        assertEquals("\"ADMIN\"", JsonMapper.builder().build().writeValueAsString(Role.ADMIN));
    }

    @Test
    void deserializesTheUserRoleByName() {
        // Read a standard role name from JSON using the application's mapper.
        assertEquals(Role.USER, JsonMapper.builder().build().readValue("\"USER\"", Role.class));
    }

    @Test
    void rejectsAnUnknownRoleName() {
        // Reject an unknown role instead of mapping it to an existing privilege.
        assertThrows(IllegalArgumentException.class, () -> Role.valueOf("OWNER"));
    }
}
