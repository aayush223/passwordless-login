package com.devlogistic.auth.util;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private static final String SECRET = "test-secret-that-is-long-enough-for-hmac-sha-256-signing";

    @Test
    void generatesAndValidatesSignedTokens() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);

        String token = jwtUtil.generateToken("user@example.com", UUID.randomUUID());

        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("user@example.com", jwtUtil.extractEmail(token));
    }

    @Test
    void rejectsTamperedTokens() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);
        String token = jwtUtil.generateToken("user@example.com", UUID.randomUUID());

        assertFalse(jwtUtil.isTokenValid(token + "tampered"));
    }
}
