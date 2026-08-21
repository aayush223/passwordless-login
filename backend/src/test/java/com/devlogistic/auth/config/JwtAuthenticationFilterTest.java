package com.devlogistic.auth.config;

import com.devlogistic.auth.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "test-secret-that-is-long-enough-for-hmac-sha-256-signing";

    @Test
    void authenticatesRequestsWithValidBearerToken() throws Exception {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwtUtil.generateToken("user@example.com", UUID.randomUUID()));
        AtomicReference<Authentication> authenticationAtChain = new AtomicReference<>();

        try {
            filter.doFilter(request, new MockHttpServletResponse(), (req, res) ->
                    authenticationAtChain.set(SecurityContextHolder.getContext().getAuthentication())
            );

            assertEquals("user@example.com", authenticationAtChain.get().getName());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void leavesRequestsWithoutBearerTokenUnauthenticated() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(new JwtUtil(SECRET, 60_000));
        AtomicReference<Authentication> authenticationAtChain = new AtomicReference<>();

        try {
            filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), (req, res) ->
                    authenticationAtChain.set(SecurityContextHolder.getContext().getAuthentication())
            );

            assertNull(authenticationAtChain.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
