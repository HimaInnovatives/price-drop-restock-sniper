package com.sniper.notification.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailNotificationServiceTest {

    private JavaMailSender mailSender;
    private EmailNotificationService emailService;

    @BeforeEach
    void setUp() throws Exception {
        mailSender = mock(JavaMailSender.class);
        emailService = new EmailNotificationService(mailSender);

        Field senderEmailField =
                EmailNotificationService.class.getDeclaredField("senderEmail");

        senderEmailField.setAccessible(true);
        senderEmailField.set(emailService, "test@example.com");
    }

    @Test
    void sendNotificationShouldSendEmailSuccessfully() {
        emailService.sendNotification(
                "recipient@example.com",
                "Price Drop Alert",
                "The product price has dropped."
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage sentMail = captor.getValue();

        assertEquals("test@example.com", sentMail.getFrom());
        assertArrayEquals(
                new String[]{"recipient@example.com"},
                sentMail.getTo()
        );
        assertEquals("Price Drop Alert", sentMail.getSubject());
        assertEquals(
                "The product price has dropped.",
                sentMail.getText()
        );
    }

    @Test
    void sendNotificationShouldThrowExceptionWhenSendingFails() {
        doThrow(new RuntimeException("Mock email failure"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> emailService.sendNotification(
                        "recipient@example.com",
                        "Price Drop Alert",
                        "Test message"
                )
        );

        assertEquals(
                "Failed to send notification email",
                exception.getMessage()
        );

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
