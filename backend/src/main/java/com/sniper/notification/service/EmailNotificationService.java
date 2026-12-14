
package com.sniper.notification.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNotification(
            String recipient,
            String subject,
            String message) {

        try {
            SimpleMailMessage mail = new SimpleMailMessage();

            mail.setFrom(senderEmail);
            mail.setTo(recipient);
            mail.setSubject(subject);
            mail.setText(message);

            mailSender.send(mail);

            System.out.println("Email sent successfully to: " + recipient);

        } catch (Exception e) {
            System.err.println("Email sending failed: " + e.getMessage());
            throw new RuntimeException("Failed to send notification email", e);
        }
    }
}
