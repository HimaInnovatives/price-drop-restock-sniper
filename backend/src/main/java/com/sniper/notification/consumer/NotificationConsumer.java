
package com.sniper.notification.consumer;

import com.sniper.notification.model.Subscriber;
import com.sniper.notification.provider.MockSubscriberProvider;
import com.sniper.notification.service.PriceDropProcessingService;
import com.sniper.notification.service.RestockProcessingService;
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
            System.err.println("Received null price-drop message");
            return;
        }

        String eventId = getString(message, "eventId");
        Long productId = getLong(message, "productId");
        String productName = getString(message, "productName");
        Double previousPrice = getDouble(message, "previousPrice");
        Double currentPrice = getDouble(message, "currentPrice");
        String currency = getString(message, "currency");

        if (eventId == null || eventId.isBlank()
                || productId == null
                || previousPrice == null
                || currentPrice == null) {

            System.err.println("Invalid price-drop message: " + message);
            return;
        }

        List<Subscriber> subscribers =
                subscriberProvider.getSubscribers(productId);

        priceDropService.processPriceDrop(
                eventId,
                productId,
                productName,
                previousPrice,
                currentPrice,
                currency,
                subscribers
        );
    }

    @RabbitListener(queues = "notification.restock.queue")
    public void receiveRestock(Map<String, Object> message) {

        if (message == null) {
            System.err.println("Received null restock message");
            return;
        }

        String eventId = getString(message, "eventId");
        Long productId = getLong(message, "productId");
        String productName = getString(message, "productName");
        Boolean previousInStock =
                getBoolean(message, "previousInStock");
        Boolean currentInStock =
                getBoolean(message, "currentInStock");

        if (eventId == null || eventId.isBlank()
                || productId == null
                || previousInStock == null
                || currentInStock == null) {

            System.err.println("Invalid restock message: " + message);
            return;
        }

        List<Subscriber> subscribers =
                subscriberProvider.getSubscribers(productId);

        restockService.processRestock(
                eventId,
                productId,
                productName,
                previousInStock,
                currentInStock,
                subscribers
        );
    }

    private String getString(
            Map<String, Object> message,
            String key) {

        Object value = message.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private Long getLong(
            Map<String, Object> message,
            String key) {

        Object value = message.get(key);

        if (value instanceof Number number) {
            return number.longValue();
        }

        try {
            return value == null ? null : Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double getDouble(
            Map<String, Object> message,
            String key) {

        Object value = message.get(key);

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        try {
            return value == null ? null : Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Boolean getBoolean(
            Map<String, Object> message,
            String key) {

        Object value = message.get(key);

        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }

        if (value != null) {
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
