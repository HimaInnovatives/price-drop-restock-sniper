package com.sniper.notification.service;

import com.sniper.notification.model.Subscriber;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceDropProcessingService {

    private final EmailNotificationService emailService;
    private final TelegramNotificationService telegramService;
    private final ProcessedEventTracker eventTracker;

    public PriceDropProcessingService(
            EmailNotificationService emailService,
            TelegramNotificationService telegramService,
            ProcessedEventTracker eventTracker) {

        this.emailService = emailService;
        this.telegramService = telegramService;
        this.eventTracker = eventTracker;
    }

    public void processPriceDrop(
            String eventId,
            Long productId,
            String productName,
            Double currentPrice,
            String currency,
            List<Subscriber> subscribers) {

        if (eventId == null || eventId.isBlank()
                || productId == null
                || currentPrice == null
                || subscribers == null) {

            System.out.println("Invalid price-drop event. Processing skipped.");
            return;
        }

        for (Subscriber subscriber : subscribers) {

            if (subscriber == null
                    || subscriber.getUserId() == null
                    || !Boolean.TRUE.equals(subscriber.getNotifyDrop())
                    || subscriber.getMaxPrice() == null
                    || currentPrice > subscriber.getMaxPrice()) {

                continue;
            }

            String message = "Price drop alert!\n"
                    + "Product: " + productName + "\n"
                    + "Current price: " + currency + " " + currentPrice;

            String subject = "Price Drop Alert: " + productName;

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
            System.out.println("Duplicate email delivery skipped for: " + userId);
            return;
        }

        try {
            emailService.sendNotification(
                    subscriber.getEmail(), subject, message);

        } catch (Exception e) {
            eventTracker.markDeliveryFailed(eventId, userId, "EMAIL");
            System.err.println("Email delivery failed for " + userId
                    + ": " + e.getMessage());
        }
    }

    private void sendTelegram(
            String eventId,
            Subscriber subscriber,
            String message) {

        String userId = String.valueOf(subscriber.getUserId());

        if (!eventTracker.isNewDelivery(eventId, userId, "TELEGRAM")) {
            System.out.println("Duplicate Telegram delivery skipped for: " + userId);
            return;
        }

        try {
            telegramService.sendNotification(
                    subscriber.getTelegramChatId(), message);

        } catch (Exception e) {
            eventTracker.markDeliveryFailed(eventId, userId, "TELEGRAM");
            System.err.println("Telegram delivery failed for " + userId
                    + ": " + e.getMessage());
        }
    }
}

