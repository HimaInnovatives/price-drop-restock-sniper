package com.sniper.notification.service;

import com.sniper.notification.model.Subscriber;
import org.springframework.stereotype.Service;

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

            System.out.println("Invalid restock event or no stock transition. Processing skipped.");
            return;
        }

        for (Subscriber subscriber : subscribers) {

            if (subscriber == null
                    || subscriber.getUserId() == null
                    || !Boolean.TRUE.equals(subscriber.getNotifyRestock())) {
                continue;
            }

            String subject = "Restock Alert: " + productName;

            String message = "Product is back in stock!\n"
                    + "Product: " + productName;

            if (Boolean.TRUE.equals(subscriber.getEmailEnabled())
                    && subscriber.getEmail() != null
                    && !subscriber.getEmail().isBlank()) {

                sendEmail(eventId, subscriber, subject, message);
            }

            if (Boolean.TRUE.equals(subscriber.getTelegramEnabled())
                    && subscriber.getTelegramChatId() != null
                    && !subscriber.getTelegramChatId().isBlank()) {

                sendTelegram(eventId, subscriber, message);
            }
        }
    }

    private void sendEmail(
            String eventId,
            Subscriber subscriber,
            String subject,
            String message) {

        String userId = String.valueOf(subscriber.getUserId());

        if (!eventTracker.isNewDelivery(eventId, userId, "EMAIL")) {
            System.out.println("Duplicate restock email skipped for: " + userId);
            return;
        }

        try {
            emailService.sendNotification(
                    subscriber.getEmail(), subject, message);

        } catch (Exception e) {
            eventTracker.markDeliveryFailed(eventId, userId, "EMAIL");
            System.err.println("Restock email failed for " + userId
                    + ": " + e.getMessage());
        }
    }

    private void sendTelegram(
            String eventId,
            Subscriber subscriber,
            String message) {

        String userId = String.valueOf(subscriber.getUserId());

        if (!eventTracker.isNewDelivery(eventId, userId, "TELEGRAM")) {
            System.out.println("Duplicate restock Telegram skipped for: " + userId);
            return;
        }

        try {
            telegramService.sendNotification(
                    subscriber.getTelegramChatId(), message);

        } catch (Exception e) {
            eventTracker.markDeliveryFailed(eventId, userId, "TELEGRAM");
            System.err.println("Restock Telegram failed for " + userId
                    + ": " + e.getMessage());
        }
    }
}

