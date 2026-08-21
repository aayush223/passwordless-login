package com.devlogistic.auth.controller;

import com.devlogistic.auth.dto.ApiResponse;
import com.devlogistic.auth.dto.AuthResponse;
import com.devlogistic.auth.dto.CurrentUserResponse;
import com.devlogistic.auth.dto.OtpRequest;
import com.devlogistic.auth.dto.OtpSendResponse;
import com.devlogistic.auth.dto.OtpVerifyRequest;
import com.devlogistic.auth.service.EmailService;
import com.devlogistic.auth.service.OtpService;
import com.devlogistic.auth.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OtpService otpService;
    private final RateLimitService rateLimitService;

    /**
     * POST /api/auth/send-otp
     * Accepts an email, generates a hashed OTP, and sends it through the configured mail server.
     * Never returns the plaintext OTP in the response.
     */
    @PostMapping("/send-otp")
    public ResponseEntity<OtpSendResponse> sendOtp(
            @Valid @RequestBody OtpRequest request,
            HttpServletRequest servletRequest
    ) {
        rateLimitService.checkOtpRequest(request.getEmail().toLowerCase().trim(), servletRequest.getRemoteAddr());
        return ResponseEntity.ok(otpService.generateAndSendOtp(request.getEmail()));
    }

    /**
     * POST /api/auth/verify-otp
     * Verifies the submitted OTP against the stored BCrypt hash.
     * On success: creates user if new, returns JWT, deletes OTP record.
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        AuthResponse response = otpService.verifyOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> currentUser(Authentication authentication) {
        return ResponseEntity.ok(new CurrentUserResponse(authentication.getName()));
    }

    // ---- Exception Handlers ----

    @ExceptionHandler(OtpService.TooManyRequestsException.class)
    public ResponseEntity<ApiResponse> handleTooManyRequests(OtpService.TooManyRequestsException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ApiResponse(ex.getMessage()));
    }

    @ExceptionHandler(OtpService.InvalidOtpException.class)
    public ResponseEntity<ApiResponse> handleInvalidOtp(OtpService.InvalidOtpException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse(ex.getMessage()));
    }

    @ExceptionHandler(RateLimitService.RateLimitExceededException.class)
    public ResponseEntity<ApiResponse> handleRateLimitExceeded(RateLimitService.RateLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()))
                .body(new ApiResponse(ex.getMessage()));
    }

    @ExceptionHandler(EmailService.EmailDeliveryException.class)
    public ResponseEntity<ApiResponse> handleEmailDeliveryFailure(EmailService.EmailDeliveryException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiResponse(ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse> handleOtpRace(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse("Another OTP request is being processed. Please try again."));
    }
}
