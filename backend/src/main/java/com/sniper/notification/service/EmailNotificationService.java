
package com.sniper.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class EmailNotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final String senderEmail;

    public EmailNotificationService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String senderEmail) {
        this.mailSender = mailSender;
        this.senderEmail = senderEmail;
    }

    public void sendNotification(
            String recipient,
            String subject,
            String message) {

        if (!StringUtils.hasText(recipient)) {
            throw new IllegalArgumentException("Email recipient is required");
        }

        if (!StringUtils.hasText(subject)) {
            throw new IllegalArgumentException("Email subject is required");
        }

        if (!StringUtils.hasText(message)) {
            throw new IllegalArgumentException("Email message is required");
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(senderEmail);
            mail.setTo(recipient);
            mail.setSubject(subject);
            mail.setText(message);

            mailSender.send(mail);

            logger.info("Email notification sent successfully");

        } catch (Exception e) {
            logger.error("Email notification delivery failed", e);
            throw new RuntimeException(
                    "Failed to send notification email", e);
        }
    }
}
