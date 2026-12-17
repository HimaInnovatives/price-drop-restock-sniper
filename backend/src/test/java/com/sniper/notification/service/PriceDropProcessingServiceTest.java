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
                emailService, telegramService, eventTracker);
    }

    private Subscriber createSubscriber(
            Double minPrice,
            Double maxPrice,
            Boolean notifyDrop,
            Boolean emailEnabled,
            Boolean telegramEnabled) {

        return new Subscriber(
                1L,
                "user@example.com",
                "telegram-123",
                minPrice,
                maxPrice,
                notifyDrop,
                true,
                emailEnabled,
                telegramEnabled);
    }

    @Test
    void shouldNotifyWhenCurrentPriceEqualsMaxPrice() {

        Subscriber subscriber =
                createSubscriber(1000.0, 2000.0, true, true, false);

        processingService.processPriceDrop(
                "event-101", 1L, "Laptop", 2000.0, "INR",
                List.of(subscriber));

        verify(emailService).sendNotification(
                eq("user@example.com"),
                eq("Price Drop Alert: Laptop"),
                contains("2000.0"));

        verifyNoInteractions(telegramService);
    }

    @Test
    void shouldNotifyWhenCurrentPriceIsBelowMinPrice() {

        Subscriber subscriber =
                createSubscriber(1500.0, 2000.0, true, true, false);

        processingService.processPriceDrop(
                "event-102", 1L, "Laptop", 1000.0, "INR",
                List.of(subscriber));

        verify(emailService).sendNotification(
                eq("user@example.com"),
                anyString(),
                anyString());
    }

    @Test
    void shouldNotNotifyWhenCurrentPriceExceedsMaxPrice() {

        Subscriber subscriber =
                createSubscriber(1000.0, 2000.0, true, true, true);

        processingService.processPriceDrop(
                "event-103", 1L, "Laptop", 2500.0, "INR",
                List.of(subscriber));

        verifyNoInteractions(emailService, telegramService);
    }

    @Test
    void shouldNotNotifyWhenNotifyDropIsDisabled() {

        Subscriber subscriber =
                createSubscriber(1000.0, 2000.0, false, true, true);

        processingService.processPriceDrop(
                "event-104", 1L, "Laptop", 1500.0, "INR",
                List.of(subscriber));

        verifyNoInteractions(emailService, telegramService);
    }

    @Test
    void shouldSendOnlyEnabledNotificationChannel() {

        Subscriber subscriber =
                createSubscriber(1000.0, 2000.0, true, false, true);

        processingService.processPriceDrop(
                "event-105", 1L, "Laptop", 1500.0, "INR",
                List.of(subscriber));

        verifyNoInteractions(emailService);

        verify(telegramService).sendNotification(
                eq("telegram-123"),
                contains("1500.0"));
    }

    @Test
    void failedEmailShouldAllowRetry() {

        Subscriber subscriber =
                createSubscriber(1000.0, 2000.0, true, true, false);

        doThrow(new RuntimeException("Email service unavailable"))
                .doNothing()
                .when(emailService)
                .sendNotification(anyString(), anyString(), anyString());

        processingService.processPriceDrop(
                "event-106", 1L, "Laptop", 1500.0, "INR",
                List.of(subscriber));

        processingService.processPriceDrop(
                "event-106", 1L, "Laptop", 1500.0, "INR",
                List.of(subscriber));

        verify(emailService, times(2)).sendNotification(
                anyString(), anyString(), anyString());
    }
}

