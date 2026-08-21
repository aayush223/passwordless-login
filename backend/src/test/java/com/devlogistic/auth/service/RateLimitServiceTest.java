package com.devlogistic.auth.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitServiceTest {

    @Test
    void limitsRepeatedRequestsForOneEmail() {
        RateLimitService service = new RateLimitService(60, 2, 10);

        service.checkOtpRequest("user@example.com", "127.0.0.1");
        service.checkOtpRequest("user@example.com", "127.0.0.1");
        RateLimitService.RateLimitExceededException exception = assertThrows(
                RateLimitService.RateLimitExceededException.class,
                () -> service.checkOtpRequest("user@example.com", "127.0.0.1")
        );

        assertEquals("Too many OTP requests for this email address.", exception.getMessage());
        assertTrue(exception.getRetryAfterSeconds() > 0);
    }

    @Test
    void limitsRequestsFromOneNetworkAcrossDifferentEmails() {
        RateLimitService service = new RateLimitService(60, 10, 2);

        assertDoesNotThrow(() -> service.checkOtpRequest("first@example.com", "127.0.0.1"));
        assertDoesNotThrow(() -> service.checkOtpRequest("second@example.com", "127.0.0.1"));
        RateLimitService.RateLimitExceededException exception = assertThrows(
                RateLimitService.RateLimitExceededException.class,
                () -> service.checkOtpRequest("third@example.com", "127.0.0.1")
        );

        assertEquals("Too many OTP requests from this network.", exception.getMessage());
    }
}
