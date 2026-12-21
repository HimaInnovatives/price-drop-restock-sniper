
package com.sniper.notification.service;

import com.sniper.notification.model.Subscriber;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
            Double previousPrice,
            Double currentPrice,
            String currency,
            List<Subscriber> subscribers) {

        if (eventId == null || eventId.isBlank()
                || productId == null
                || previousPrice == null
                || currentPrice == null
                || !Double.isFinite(previousPrice)
                || !Double.isFinite(currentPrice)
                || previousPrice <= 0
                || currentPrice < 0
                || currentPrice >= previousPrice
                || subscribers == null) {

            throw new IllegalArgumentException(
                    "Invalid price-drop event");
        }

        double savings = previousPrice - currentPrice;
        double percentageSaved = (savings / previousPrice) * 100;

        String formattedCurrency =
                currency == null || currency.isBlank()
                        ? ""
                        : currency + " ";

        List<RuntimeException> failures = new ArrayList<>();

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
                    + "Previous price: " + formattedCurrency + previousPrice + "\n"
                    + "Current price: " + formattedCurrency + currentPrice + "\n"
                    + "You save: " + formattedCurrency + savings
                    + String.format(" (%.2f%%)", percentageSaved);

            String subject = "Price Drop Alert: " + productName;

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
                    "One or more price-drop notification deliveries failed");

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
                    "Email delivery failed for user " + userId, e);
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
                    "Telegram delivery failed for user " + userId, e);
        }
    }
}
