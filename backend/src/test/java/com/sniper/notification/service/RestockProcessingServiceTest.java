
package com.sniper.notification.service;

import com.sniper.notification.model.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RestockProcessingServiceTest {

    private EmailNotificationService emailService;
    private TelegramNotificationService telegramService;
    private ProcessedEventTracker eventTracker;
    private RestockProcessingService processingService;

    @BeforeEach
    void setUp() {
        emailService = mock(EmailNotificationService.class);
        telegramService = mock(TelegramNotificationService.class);
        eventTracker = new ProcessedEventTracker();

        processingService = new RestockProcessingService(
                emailService, telegramService, eventTracker);
    }

    private Subscriber createSubscriber(
            Boolean notifyRestock,
            Boolean emailEnabled,
            Boolean telegramEnabled) {

        return new Subscriber(
                1L,
                "user@example.com",
                "telegram-123",
                null,
                null,
                true,
                notifyRestock,
                emailEnabled,
                telegramEnabled);
    }

    @Test
    void shouldNotifyWhenProductComesBackInStock() {

        Subscriber subscriber = createSubscriber(true, true, false);

        processingService.processRestock(
                "event-201", 1L, "Laptop",
                false, true, List.of(subscriber));

        verify(emailService).sendNotification(
                eq("user@example.com"),
                eq("Restock Alert: Laptop"),
                contains("back in stock"));

        verifyNoInteractions(telegramService);
    }

    @Test
    void shouldNotNotifyWhenProductWasAlreadyInStock() {

        Subscriber subscriber = createSubscriber(true, true, true);

        processingService.processRestock(
                "event-202", 1L, "Laptop",
                true, true, List.of(subscriber));

        verifyNoInteractions(emailService, telegramService);
    }

    @Test
    void shouldNotNotifyWhenProductBecomesOutOfStock() {

        Subscriber subscriber = createSubscriber(true, true, true);

        processingService.processRestock(
                "event-203", 1L, "Laptop",
                true, false, List.of(subscriber));

        verifyNoInteractions(emailService, telegramService);
    }

    @Test
    void shouldNotNotifyWhenRestockPreferenceIsDisabled() {

        Subscriber subscriber = createSubscriber(false, true, true);

        processingService.processRestock(
                "event-204", 1L, "Laptop",
                false, true, List.of(subscriber));

        verifyNoInteractions(emailService, telegramService);
    }

    @Test
    void shouldSendOnlyEnabledNotificationChannel() {

        Subscriber subscriber = createSubscriber(true, false, true);

        processingService.processRestock(
                "event-205", 1L, "Laptop",
                false, true, List.of(subscriber));

        verifyNoInteractions(emailService);

        verify(telegramService).sendNotification(
                eq("telegram-123"),
                contains("back in stock"));
    }

    @Test
    void failedEmailShouldAllowRetry() {

        Subscriber subscriber = createSubscriber(true, true, false);

        doThrow(new RuntimeException("Email service unavailable"))
                .doNothing()
                .when(emailService)
                .sendNotification(anyString(), anyString(), anyString());

        assertThrows(RuntimeException.class, () ->
                processingService.processRestock(
                        "event-206", 1L, "Laptop",
                        false, true, List.of(subscriber)));

        processingService.processRestock(
                "event-206", 1L, "Laptop",
                false, true, List.of(subscriber));

        verify(emailService, times(2)).sendNotification(
                anyString(), anyString(), anyString());
    }

    @Test
    void telegramShouldStillBeAttemptedWhenEmailFails() {

        Subscriber subscriber = createSubscriber(true, true, true);

        doThrow(new RuntimeException("Email service unavailable"))
                .when(emailService)
                .sendNotification(anyString(), anyString(), anyString());

        assertThrows(RuntimeException.class, () ->
                processingService.processRestock(
                        "event-207", 1L, "Laptop",
                        false, true, List.of(subscriber)));

        verify(emailService, times(1)).sendNotification(
                anyString(), anyString(), anyString());

        verify(telegramService, times(1)).sendNotification(
                eq("telegram-123"), anyString());
    }

    @Test
    void successfulEmailShouldNotBeDuplicatedWhenTelegramFails() {

        Subscriber subscriber = createSubscriber(true, true, true);

        doThrow(new RuntimeException("Telegram unavailable"))
                .doNothing()
                .when(telegramService)
                .sendNotification(anyString(), anyString());

        assertThrows(RuntimeException.class, () ->
                processingService.processRestock(
                        "event-208", 1L, "Laptop",
                        false, true, List.of(subscriber)));

        processingService.processRestock(
                "event-208", 1L, "Laptop",
                false, true, List.of(subscriber));

        verify(emailService, times(1)).sendNotification(
                anyString(), anyString(), anyString());

        verify(telegramService, times(2)).sendNotification(
                anyString(), anyString());
    }
}
