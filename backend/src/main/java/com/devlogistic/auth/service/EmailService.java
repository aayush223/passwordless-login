package com.devlogistic.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.mail.MailException;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Sends the OTP email before the request succeeds. A delivery failure is propagated so
     * the surrounding OTP transaction is rolled back instead of leaving an unusable code.
     */
    public void sendOtpEmail(String toEmail, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Dev-Logistic: Your Login OTP");
            message.setText(
                "Your one-time password (OTP) for Dev-Logistic is:\n\n"
                + "    " + otp + "\n\n"
                + "This code expires in 60 seconds.\n"
                + "If you did not request this, please ignore this email."
            );

            mailSender.send(message);
            log.info("OTP email accepted by the configured mail server");
        } catch (MailException e) {
            log.warn("OTP email delivery failed: {}", e.getClass().getSimpleName());
            throw new EmailDeliveryException("Unable to send the OTP email. Please try again shortly.");
        }
    }

    public static class EmailDeliveryException extends RuntimeException {
        public EmailDeliveryException(String message) {
            super(message);
        }
    }
}
