package com.devlogistic.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RateLimitService {

    private final ConcurrentHashMap<String, RateLimitWindow> emailLimits = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, RateLimitWindow> ipLimits = new ConcurrentHashMap<>();
    private final long windowSeconds;
    private final int maxRequestsPerEmail;
    private final int maxRequestsPerIp;

    public RateLimitService(
            @Value("${app.rate-limit.window-seconds:600}") long windowSeconds,
            @Value("${app.rate-limit.max-requests-per-email:5}") int maxRequestsPerEmail,
            @Value("${app.rate-limit.max-requests-per-ip:20}") int maxRequestsPerIp
    ) {
        this.windowSeconds = windowSeconds;
        this.maxRequestsPerEmail = maxRequestsPerEmail;
        this.maxRequestsPerIp = maxRequestsPerIp;
    }

    public void checkOtpRequest(String email, String clientIp) {
        enforce(ipLimits, clientIp, maxRequestsPerIp, "Too many OTP requests from this network.");
        enforce(emailLimits, email, maxRequestsPerEmail, "Too many OTP requests for this email address.");
    }

    private void enforce(
            ConcurrentHashMap<String, RateLimitWindow> limits,
            String key,
            int maximumRequests,
            String errorMessage
    ) {
        Instant now = Instant.now();
        AtomicLong retryAfterSeconds = new AtomicLong();

        limits.compute(key, (ignored, window) -> {
            if (window == null || isExpired(window, now)) {
                return new RateLimitWindow(now, 1);
            }

            if (window.requestCount() >= maximumRequests) {
                retryAfterSeconds.set(secondsUntilReset(window, now));
                return window;
            }

            return new RateLimitWindow(window.startedAt(), window.requestCount() + 1);
        });

        if (retryAfterSeconds.get() > 0) {
            throw new RateLimitExceededException(errorMessage, retryAfterSeconds.get());
        }
    }

    @Scheduled(fixedDelayString = "${app.rate-limit.cleanup-interval-ms:900000}")
    void removeExpiredBuckets() {
        Instant now = Instant.now();
        emailLimits.entrySet().removeIf(entry -> isExpired(entry.getValue(), now));
        ipLimits.entrySet().removeIf(entry -> isExpired(entry.getValue(), now));
    }

    private boolean isExpired(RateLimitWindow window, Instant now) {
        return !now.isBefore(window.startedAt().plusSeconds(windowSeconds));
    }

    private long secondsUntilReset(RateLimitWindow window, Instant now) {
        long seconds = Duration.between(now, window.startedAt().plusSeconds(windowSeconds)).toSeconds();
        return Math.max(1, seconds + 1);
    }

    private record RateLimitWindow(Instant startedAt, int requestCount) {
    }

    public static class RateLimitExceededException extends RuntimeException {
        private final long retryAfterSeconds;

        public RateLimitExceededException(String message, long retryAfterSeconds) {
            super(message);
            this.retryAfterSeconds = retryAfterSeconds;
        }

        public long getRetryAfterSeconds() {
            return retryAfterSeconds;
        }
    }
}
