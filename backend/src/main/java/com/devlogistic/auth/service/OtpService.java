package com.devlogistic.auth.service;

import com.devlogistic.auth.dto.AuthResponse;
import com.devlogistic.auth.dto.OtpSendResponse;
import com.devlogistic.auth.entity.OtpVerification;
import com.devlogistic.auth.entity.User;
import com.devlogistic.auth.repository.OtpVerificationRepository;
import com.devlogistic.auth.repository.UserRepository;
import com.devlogistic.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;
    private static final int COOLDOWN_SECONDS = 30;

    /**
     * Generate and send an OTP for the given email.
     * Includes spam prevention: rejects requests if an active OTP was created less than 30 seconds ago.
     */
    @Transactional
    public OtpSendResponse generateAndSendOtp(String email) {
        String normalizedEmail = email.toLowerCase().trim();

        // Spam prevention: check if an active OTP exists and was created recently
        Optional<OtpVerification> existingOtp = otpRepository.findByEmail(normalizedEmail);
        if (existingOtp.isPresent()) {
            OtpVerification existing = existingOtp.get();
            LocalDateTime cooldownThreshold = LocalDateTime.now().minusSeconds(COOLDOWN_SECONDS);

            if (existing.getCreatedAt().isAfter(cooldownThreshold) &&
                existing.getExpiresAt().isAfter(LocalDateTime.now())) {
                throw new TooManyRequestsException(
                    "Please wait before requesting a new OTP. Try again in a few seconds."
                );
            }
        }

        // The pessimistic repository lock serializes replacement of an existing code.
        existingOtp.ifPresent(otpRepository::delete);
        otpRepository.flush();

        // Generate 6-digit OTP using SecureRandom
        String otp = generateOtp();

        // Hash the OTP with BCrypt
        String otpHash = passwordEncoder.encode(otp);

        // Store the hashed OTP
        OtpVerification verification = new OtpVerification();
        verification.setEmail(normalizedEmail);
        verification.setOtpHash(otpHash);
        verification.setExpiresAt(LocalDateTime.now().plusSeconds(OTP_EXPIRY_SECONDS));
        verification.setAttempts(0);

        // Flush before sending mail so a unique-constraint race cannot send an unusable code.
        otpRepository.saveAndFlush(verification);

        // Delivery failures are propagated and roll back the new OTP record.
        emailService.sendOtpEmail(normalizedEmail, otp);

        log.info("OTP generated and dispatched");
        return new OtpSendResponse(
                "OTP sent",
                OTP_EXPIRY_SECONDS,
                COOLDOWN_SECONDS
        );
    }

    /**
     * Verify the OTP and return a JWT on success.
     * Creates the user record if they don't exist yet.
     */
    @Transactional
    public AuthResponse verifyOtp(String email, String otp) {
        String normalizedEmail = email.toLowerCase().trim();

        // Look up the OTP record
        OtpVerification verification = otpRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidOtpException("No OTP found for this email. Please request a new one."));

        // Check attempt limit
        if (verification.getAttempts() >= MAX_ATTEMPTS) {
            otpRepository.delete(verification);
            throw new InvalidOtpException("Too many failed attempts. Please request a new OTP.");
        }

        // Check expiry
        if (LocalDateTime.now().isAfter(verification.getExpiresAt())) {
            otpRepository.delete(verification);
            throw new InvalidOtpException("OTP has expired. Please request a new one.");
        }

        // Verify OTP against hash
        if (!passwordEncoder.matches(otp, verification.getOtpHash())) {
            verification.setAttempts(verification.getAttempts() + 1);
            otpRepository.save(verification);
            int remaining = MAX_ATTEMPTS - verification.getAttempts();
            throw new InvalidOtpException(
                "Invalid OTP. " + remaining + " attempt(s) remaining."
            );
        }

        // OTP is valid — find or create the user
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(normalizedEmail);
                    return userRepository.save(newUser);
                });

        // Generate JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getId());

        // Delete the OTP record to prevent reuse
        otpRepository.delete(verification);

        log.info("OTP verified successfully for {}. User ID: {}", normalizedEmail, user.getId());

        return new AuthResponse(token, user.getEmail(), "Login successful");
    }

    /**
     * Generates a cryptographically secure 6-digit OTP.
     */
    private String generateOtp() {
        int otpNumber = secureRandom.nextInt(900000) + 100000; // 100000 to 999999
        return String.valueOf(otpNumber);
    }

    // Custom exception classes
    public static class TooManyRequestsException extends RuntimeException {
        public TooManyRequestsException(String message) {
            super(message);
        }
    }

    public static class InvalidOtpException extends RuntimeException {
        public InvalidOtpException(String message) {
            super(message);
        }
    }
}
