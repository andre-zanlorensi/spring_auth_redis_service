package dev.zanlorensi.auth_redis_service.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {
    @Test
    @DisplayName("getAuthority should return corret role name")
    void getAuthority_shouldReturnCorretRoleName() {
        assertEquals("ROLE_USER", Role.ROLE_USER.getAuthority());
        assertEquals("ROLE_ADMIN", Role.ROLE_ADMIN.getAuthority());
    }

}