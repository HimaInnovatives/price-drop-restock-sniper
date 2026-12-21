
package com.sniper.notification.service;

import com.sniper.notification.model.Subscriber;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RestockProcessingService {

    private final EmailNotificationService emailService;
    private final TelegramNotificationService telegramService;
    private final ProcessedEventTracker eventTracker;

    public RestockProcessingService(
            EmailNotificationService emailService,
            TelegramNotificationService telegramService,
            ProcessedEventTracker eventTracker) {

        this.emailService = emailService;
        this.telegramService = telegramService;
        this.eventTracker = eventTracker;
    }

    public void processRestock(
            String eventId,
            Long productId,
            String productName,
            Boolean previousInStock,
            Boolean currentInStock,
            List<Subscriber> subscribers) {

        if (eventId == null || eventId.isBlank()
                || productId == null
                || subscribers == null
                || !Boolean.FALSE.equals(previousInStock)
                || !Boolean.TRUE.equals(currentInStock)) {

            return;
        }

        List<RuntimeException> failures = new ArrayList<>();

        for (Subscriber subscriber : subscribers) {

            if (subscriber == null
                    || subscriber.getUserId() == null
                    || !Boolean.TRUE.equals(subscriber.getNotifyRestock())) {
                continue;
            }

            String subject = "Restock Alert: " + productName;

            String message = "Product is back in stock!\n"
                    + "Product: " + productName;

            // Attempt EMAIL independently.
            if (Boolean.TRUE.equals(subscriber.getEmailEnabled())
                    && subscriber.getEmail() != null
                    && !subscriber.getEmail().isBlank()) {

                try {
                    sendEmail(eventId, subscriber, subject, message);
                } catch (RuntimeException e) {
                    failures.add(e);
                }
            }

            // Attempt TELEGRAM even if EMAIL failed.
            if (Boolean.TRUE.equals(subscriber.getTelegramEnabled())
                    && subscriber.getTelegramChatId() != null
                    && !subscriber.getTelegramChatId().isBlank()) {

                try {
                    sendTelegram(eventId, subscriber, message);
                } catch (RuntimeException e) {
                    failures.add(e);
                }
            }
        }

        if (!failures.isEmpty()) {
            RuntimeException exception = new RuntimeException(
                    "One or more restock notification deliveries failed");

            failures.forEach(exception::addSuppressed);

            throw exception;
        }
    }

    private void sendEmail(
            String eventId,
            Subscriber subscriber,
            String subject,
            String message) {

        String userId = String.valueOf(subscriber.getUserId());

        if (!eventTracker.isNewDelivery(eventId, userId, "EMAIL")) {
            return;
        }

        try {
            emailService.sendNotification(
                    subscriber.getEmail(), subject, message);

        } catch (Exception e) {
            eventTracker.markDeliveryFailed(eventId, userId, "EMAIL");

            throw new RuntimeException(
                    "Restock email delivery failed for user " + userId, e);
        }
    }

    private void sendTelegram(
            String eventId,
            Subscriber subscriber,
            String message) {

        String userId = String.valueOf(subscriber.getUserId());

        if (!eventTracker.isNewDelivery(eventId, userId, "TELEGRAM")) {
            return;
        }

        try {
            telegramService.sendNotification(
                    subscriber.getTelegramChatId(), message);

        } catch (Exception e) {
            eventTracker.markDeliveryFailed(eventId, userId, "TELEGRAM");

            throw new RuntimeException(
                    "Restock Telegram delivery failed for user " + userId, e);
        }
    }
}
