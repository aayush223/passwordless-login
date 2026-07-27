package com.devlogistic.auth.controller;

import com.devlogistic.auth.dto.ApiResponse;
import com.devlogistic.auth.dto.AuthResponse;
import com.devlogistic.auth.dto.OtpRequest;
import com.devlogistic.auth.dto.OtpVerifyRequest;
import com.devlogistic.auth.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final OtpService otpService;

    /**
     * POST /api/auth/send-otp
     * Accepts an email, generates a hashed OTP, and dispatches it asynchronously via email.
     * Never returns the plaintext OTP in the response.
     */
    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse> sendOtp(@Valid @RequestBody OtpRequest request) {
        otpService.generateAndSendOtp(request.getEmail());
        return ResponseEntity.ok(new ApiResponse("OTP sent"));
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
}
