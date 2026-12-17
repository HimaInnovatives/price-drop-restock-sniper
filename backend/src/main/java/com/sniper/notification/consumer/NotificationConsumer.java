package com.sniper.notification.consumer;

import com.sniper.notification.provider.MockSubscriberProvider;
import com.sniper.notification.service.PriceDropProcessingService;
import com.sniper.notification.service.RestockProcessingService;
import com.sniper.notification.model.Subscriber;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class NotificationConsumer {

    private final MockSubscriberProvider subscriberProvider;
    private final PriceDropProcessingService priceDropService;
    private final RestockProcessingService restockService;

    public NotificationConsumer(
            MockSubscriberProvider subscriberProvider,
            PriceDropProcessingService priceDropService,
            RestockProcessingService restockService) {

        this.subscriberProvider = subscriberProvider;
        this.priceDropService = priceDropService;
        this.restockService = restockService;
    }

    @RabbitListener(queues = "notification.price-drop.queue")
    public void receivePriceDrop(Map<String, Object> message) {

        if (message == null) {
            System.out.println("PRICE_DROP rejected: empty message");
            return;
        }

        String eventId = getString(message, "eventId");
        Long productId = getLong(message, "productId");
        String productName = getString(message, "productName");
        Double currentPrice = getDouble(message, "currentPrice");
        String currency = getString(message, "currency");

        if (eventId == null || eventId.isBlank()
                || productId == null || currentPrice == null) {
            System.out.println("PRICE_DROP rejected: invalid required fields");
            return;
        }

        List<Subscriber> subscribers =
                subscriberProvider.getSubscribers(productId);

        System.out.println("PRICE DROP EVENT RECEIVED: " + eventId);
        System.out.println("Subscribers found: " + subscribers.size());

        priceDropService.processPriceDrop(
                eventId,
                productId,
                productName,
                currentPrice,
                currency,
                subscribers
        );
    }

    @RabbitListener(queues = "notification.restock.queue")
    public void receiveRestock(Map<String, Object> message) {

        if (message == null) {
            System.out.println("RESTOCK rejected: empty message");
            return;
        }

        String eventId = getString(message, "eventId");
        Long productId = getLong(message, "productId");
        String productName = getString(message, "productName");
        Boolean previousInStock = getBoolean(message, "previousInStock");
        Boolean currentInStock = getBoolean(message, "currentInStock");

        if (eventId == null || eventId.isBlank()
                || productId == null
                || previousInStock == null
                || currentInStock == null) {
            System.out.println("RESTOCK rejected: invalid required fields");
            return;
        }

        List<Subscriber> subscribers =
                subscriberProvider.getSubscribers(productId);

        System.out.println("RESTOCK EVENT RECEIVED: " + eventId);
        System.out.println("Subscribers found: " + subscribers.size());

        restockService.processRestock(
                eventId,
                productId,
                productName,
                previousInStock,
                currentInStock,
                subscribers
        );
    }

    private String getString(Map<String, Object> message, String key) {
        Object value = message.get(key);
        return value == null ? null : value.toString();
    }

    private Long getLong(Map<String, Object> message, String key) {
        Object value = message.get(key);

        if (value instanceof Number) {
            return ((Number) value).longValue();
        }

        try {
            return value == null ? null : Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double getDouble(Map<String, Object> message, String key) {
        Object value = message.get(key);

        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }

        try {
            return value == null ? null : Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Boolean getBoolean(Map<String, Object> message, String key) {
        Object value = message.get(key);

        if (value instanceof Boolean) {
            return (Boolean) value;
        }

        if (value instanceof String) {
            String text = value.toString();

            if ("true".equalsIgnoreCase(text)) {
                return true;
            }

            if ("false".equalsIgnoreCase(text)) {
                return false;
            }
        }

        return null;
    }
}
