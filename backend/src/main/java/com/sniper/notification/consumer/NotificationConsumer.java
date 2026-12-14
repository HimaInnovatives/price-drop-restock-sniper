package com.sniper.notification.consumer;

import com.sniper.notification.service.ProcessedEventTracker;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationConsumer {

    private final ProcessedEventTracker eventTracker;

    public NotificationConsumer(ProcessedEventTracker eventTracker) {
        this.eventTracker = eventTracker;
    }

    @RabbitListener(queues = "notification.price-drop.queue")
    public void receivePriceDrop(Map<String, Object> message) {

        Object eventIdValue = message.get("eventId");

        if (eventIdValue == null || eventIdValue.toString().isBlank()) {
            System.out.println("PRICE_DROP rejected: missing eventId");
            return;
        }

        String eventId = eventIdValue.toString();

        if (!eventTracker.isNewEvent(eventId)) {
            System.out.println("Duplicate PRICE_DROP event ignored: " + eventId);
            return;
        }

        System.out.println("========== PRICE DROP EVENT RECEIVED ==========");
        System.out.println("Event Details: " + message);
        System.out.println("================================================");
    }

    @RabbitListener(queues = "notification.restock.queue")
    public void receiveRestock(Map<String, Object> message) {

        Object eventIdValue = message.get("eventId");

        if (eventIdValue == null || eventIdValue.toString().isBlank()) {
            System.out.println("RESTOCK rejected: missing eventId");
            return;
        }

        String eventId = eventIdValue.toString();

        if (!eventTracker.isNewEvent(eventId)) {
            System.out.println("Duplicate RESTOCK event ignored: " + eventId);
            return;
        }

        System.out.println("========== RESTOCK EVENT RECEIVED ==========");
        System.out.println("Event Details: " + message);
        System.out.println("============================================");
    }
}
