package com.devlogistic.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OtpSendResponse {
    private String message;
    private long expiresInSeconds;
    private long resendAvailableInSeconds;
}
