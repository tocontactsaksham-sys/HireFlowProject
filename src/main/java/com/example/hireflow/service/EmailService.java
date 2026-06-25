package com.example.hireflow.service;

import com.example.hireflow.model.enums.ApplicationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@hireflow.com}")
    private String from;

    @Async
    public void sendApplicationStatusUpdate(String toEmail,
                                            String candidateName,
                                            String jobTitle,
                                            ApplicationStatus status) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(toEmail);
            message.setSubject("HireFlow — Application update: " + jobTitle);
            message.setText(String.format(
                    "Hi %s,%n%n" +
                    "Your application for the role of '%s' has been %s.%n%n" +
                    "Log in to HireFlow to view details.%n%n" +
                    "Best regards,%nThe HireFlow Team",
                    candidateName, jobTitle, status.name().toLowerCase()
            ));
            mailSender.send(message);
            log.info("Status email sent to {} for job '{}'", toEmail, jobTitle);
        } catch (Exception e) {
            // Email failure must never break the application flow
            log.warn("Failed to send email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendWelcomeEmail(String toEmail, String name) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(toEmail);
            message.setSubject("Welcome to HireFlow!");
            message.setText(String.format(
                    "Hi %s,%n%nWelcome to HireFlow — your new home for job search and recruitment.%n%nGet started now!%n%nThe HireFlow Team",
                    name
            ));
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }
}
