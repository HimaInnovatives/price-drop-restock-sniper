
package com.sniper.notification.service;

import com.sniper.notification.model.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PriceDropProcessingServiceTest {

    private EmailNotificationService emailService;
    private TelegramNotificationService telegramService;
    private ProcessedEventTracker eventTracker;
    private PriceDropProcessingService processingService;

    @BeforeEach
    void setUp() {
        emailService = mock(EmailNotificationService.class);
        telegramService = mock(TelegramNotificationService.class);
        eventTracker = new ProcessedEventTracker();

        processingService = new PriceDropProcessingService(
                emailService,
                telegramService,
                eventTracker
        );
    }

    private Subscriber createSubscriber(
            Double minPrice,
            Double maxPrice,
            Boolean notifyDrop,
            Boolean emailEnabled,
            Boolean telegramEnabled) {

        return new Subscriber(
                1L,
                "test@example.com",
                "123456",
                minPrice,
                maxPrice,
                notifyDrop,
                true,
                emailEnabled,
                telegramEnabled
        );
    }

    @Test
    void shouldSendEmailWhenCurrentPriceEqualsMaxPrice() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, true, true, true);

        processingService.processPriceDrop(
                "event-1", 10L, "Laptop",
                2500.0, 2000.0, "INR",
                List.of(subscriber)
        );

        verify(emailService).sendNotification(
                eq("test@example.com"),
                eq("Price Drop Alert: Laptop"),
                contains("You save: INR 500.0")
        );
    }

    @Test
    void shouldSendNotificationWhenCurrentPriceIsBelowMinPrice() {
        Subscriber subscriber = createSubscriber(
                1500.0, 2000.0, true, true, false);

        processingService.processPriceDrop(
                "event-2", 10L, "Laptop",
                1500.0, 1000.0, "INR",
                List.of(subscriber)
        );

        verify(emailService).sendNotification(
                eq("test@example.com"),
                anyString(),
                anyString()
        );
    }

    @Test
    void shouldNotSendNotificationWhenPriceExceedsMaxPrice() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, true, true, true);

        processingService.processPriceDrop(
                "event-3", 10L, "Laptop",
                3000.0, 2500.0, "INR",
                List.of(subscriber)
        );

        verifyNoInteractions(emailService);
        verifyNoInteractions(telegramService);
    }

    @Test
    void shouldNotSendNotificationWhenPreferenceDisabled() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, false, true, true);

        processingService.processPriceDrop(
                "event-4", 10L, "Laptop",
                2000.0, 1500.0, "INR",
                List.of(subscriber)
        );

        verifyNoInteractions(emailService);
        verifyNoInteractions(telegramService);
    }

    @Test
    void shouldSendOnlyEnabledChannel() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, true, true, false);

        processingService.processPriceDrop(
                "event-5", 10L, "Laptop",
                2000.0, 1500.0, "INR",
                List.of(subscriber)
        );

        verify(emailService).sendNotification(
                anyString(), anyString(), anyString()
        );

        verifyNoInteractions(telegramService);
    }

    @Test
    void shouldAllowRetryAfterEmailFailure() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, true, true, false);

        doThrow(new RuntimeException("Email failed"))
                .doNothing()
                .when(emailService)
                .sendNotification(anyString(), anyString(), anyString());

        assertThrows(RuntimeException.class, () ->
                processingService.processPriceDrop(
                        "event-6", 10L, "Laptop",
                        2000.0, 1500.0, "INR",
                        List.of(subscriber)
                )
        );

        processingService.processPriceDrop(
                "event-6", 10L, "Laptop",
                2000.0, 1500.0, "INR",
                List.of(subscriber)
        );

        verify(emailService, times(2)).sendNotification(
                anyString(), anyString(), anyString()
        );
    }

    @Test
    void shouldSkipDuplicateSuccessfulDelivery() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, true, true, true);

        processingService.processPriceDrop(
                "event-7", 10L, "Laptop",
                2000.0, 1500.0, "INR",
                List.of(subscriber)
        );

        processingService.processPriceDrop(
                "event-7", 10L, "Laptop",
                2000.0, 1500.0, "INR",
                List.of(subscriber)
        );

        verify(emailService, times(1)).sendNotification(
                anyString(), anyString(), anyString()
        );

        verify(telegramService, times(1)).sendNotification(
                anyString(), anyString()
        );
    }

    @Test
    void shouldRejectInvalidPriceDropEvent() {
        Subscriber subscriber = createSubscriber(
                1000.0, 2000.0, true, true, true);

        assertThrows(IllegalArgumentException.class, () ->
                processingService.processPriceDrop(
                        "event-8", 10L, "Laptop",
                        1500.0, 2000.0, "INR",
                        List.of(subscriber)
                )
        );
    }
}
