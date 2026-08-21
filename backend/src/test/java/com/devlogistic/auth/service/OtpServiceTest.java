package com.devlogistic.auth.service;

import com.devlogistic.auth.dto.AuthResponse;
import com.devlogistic.auth.dto.OtpSendResponse;
import com.devlogistic.auth.entity.OtpVerification;
import com.devlogistic.auth.entity.User;
import com.devlogistic.auth.repository.OtpVerificationRepository;
import com.devlogistic.auth.repository.UserRepository;
import com.devlogistic.auth.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    private static final String SECRET = "test-secret-that-is-long-enough-for-hmac-sha-256-signing";

    @Mock
    private OtpVerificationRepository otpRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    private OtpService otpService;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, 60_000);
        otpService = new OtpService(otpRepository, userRepository, emailService, jwtUtil);
    }

    @Test
    void generatesHashedOtpAndSendsItToNormalizedEmail() {
        when(otpRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        OtpSendResponse response = otpService.generateAndSendOtp(" User@Example.com ");

        ArgumentCaptor<OtpVerification> verificationCaptor = ArgumentCaptor.forClass(OtpVerification.class);
        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(otpRepository).saveAndFlush(verificationCaptor.capture());
        verify(emailService).sendOtpEmail(eq("user@example.com"), otpCaptor.capture());

        OtpVerification verification = verificationCaptor.getValue();
        assertEquals("user@example.com", verification.getEmail());
        assertTrue(new BCryptPasswordEncoder().matches(otpCaptor.getValue(), verification.getOtpHash()));
        assertEquals(60, response.getExpiresInSeconds());
        assertEquals(30, response.getResendAvailableInSeconds());
    }

    @Test
    void rejectsExpiredOtpAndDeletesIt() {
        OtpVerification verification = verification("123456", LocalDateTime.now().minusSeconds(1));
        when(otpRepository.findByEmail("user@example.com")).thenReturn(Optional.of(verification));

        assertThrows(
                OtpService.InvalidOtpException.class,
                () -> otpService.verifyOtp("user@example.com", "123456")
        );

        verify(otpRepository).delete(verification);
        verify(userRepository, never()).findByEmail(any());
    }

    @Test
    void recordsFailedVerificationAttempts() {
        OtpVerification verification = verification("123456", LocalDateTime.now().plusMinutes(1));
        when(otpRepository.findByEmail("user@example.com")).thenReturn(Optional.of(verification));

        OtpService.InvalidOtpException exception = assertThrows(
                OtpService.InvalidOtpException.class,
                () -> otpService.verifyOtp("user@example.com", "000000")
        );

        assertEquals("Invalid OTP. 4 attempt(s) remaining.", exception.getMessage());
        assertEquals(1, verification.getAttempts());
        verify(otpRepository).save(verification);
    }

    @Test
    void rejectsNewOtpDuringCooldown() {
        OtpVerification existingOtp = verification("123456", LocalDateTime.now().plusMinutes(1));
        existingOtp.setCreatedAt(LocalDateTime.now());
        when(otpRepository.findByEmail("user@example.com")).thenReturn(Optional.of(existingOtp));

        assertThrows(
                OtpService.TooManyRequestsException.class,
                () -> otpService.generateAndSendOtp("user@example.com")
        );

        verify(emailService, never()).sendOtpEmail(any(), any());
    }

    @Test
    void verifiesValidOtpCreatesTokenAndDeletesOtp() {
        OtpVerification verification = verification("123456", LocalDateTime.now().plusMinutes(1));
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("user@example.com");
        when(otpRepository.findByEmail("user@example.com")).thenReturn(Optional.of(verification));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        AuthResponse response = otpService.verifyOtp("user@example.com", "123456");

        assertEquals("user@example.com", response.getEmail());
        assertTrue(jwtUtil.isTokenValid(response.getToken()));
        verify(otpRepository).delete(verification);
    }

    private OtpVerification verification(String otp, LocalDateTime expiresAt) {
        OtpVerification verification = new OtpVerification();
        verification.setEmail("user@example.com");
        verification.setOtpHash(new BCryptPasswordEncoder().encode(otp));
        verification.setExpiresAt(expiresAt);
        verification.setCreatedAt(LocalDateTime.now().minusMinutes(1));
        verification.setAttempts(0);
        return verification;
    }
}
