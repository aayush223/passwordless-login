package com.devlogistic.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
public class AsyncConfig {
    // Enables @Async annotation for asynchronous method execution.
    // Used by EmailService to send OTP emails in a background thread,
    // ensuring the API response returns immediately to the client.
}
