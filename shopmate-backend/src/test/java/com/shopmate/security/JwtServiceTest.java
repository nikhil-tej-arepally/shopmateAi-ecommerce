package com.shopmate.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwt = new JwtService("test-secret-test-secret-test-secret-123", 5);

    @Test
    void roundTripsUserId() {
        assertEquals(42L, jwt.parseUserId(jwt.create(42L)));
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        String forged = new JwtService("another-secret-another-secret-another-1", 5).create(42L);
        assertThrows(JwtException.class, () -> jwt.parseUserId(forged));
    }

    @Test
    void rejectsExpiredToken() {
        String expired = new JwtService("test-secret-test-secret-test-secret-123", -1).create(42L);
        assertThrows(JwtException.class, () -> jwt.parseUserId(expired));
    }
}
