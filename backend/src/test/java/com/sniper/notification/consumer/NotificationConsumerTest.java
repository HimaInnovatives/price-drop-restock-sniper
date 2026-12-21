
package com.sniper.notification.consumer;

import com.sniper.notification.model.Subscriber;
import com.sniper.notification.provider.MockSubscriberProvider;
import com.sniper.notification.service.PriceDropProcessingService;
import com.sniper.notification.service.RestockProcessingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

class NotificationConsumerTest {

    private MockSubscriberProvider subscriberProvider;
    private PriceDropProcessingService priceDropService;
    private RestockProcessingService restockService;
    private NotificationConsumer consumer;

    @BeforeEach
    void setUp() {
        subscriberProvider = mock(MockSubscriberProvider.class);
        priceDropService = mock(PriceDropProcessingService.class);
        restockService = mock(RestockProcessingService.class);

        consumer = new NotificationConsumer(
                subscriberProvider,
                priceDropService,
                restockService
        );
    }

    @Test
    void receivePriceDropShouldProcessValidMessage() {

        Long productId = 10L;
        List<Subscriber> subscribers = List.of();

        Map<String, Object> message = Map.of(
                "eventId", "event-101",
                "productId", productId,
                "productName", "Laptop",
                "previousPrice", 50000.0,
                "currentPrice", 45000.0,
                "currency", "INR"
        );

        when(subscriberProvider.getSubscribers(productId))
                .thenReturn(subscribers);

        consumer.receivePriceDrop(message);

        verify(subscriberProvider).getSubscribers(productId);

        verify(priceDropService).processPriceDrop(
                "event-101",
                productId,
                "Laptop",
                50000.0,
                45000.0,
                "INR",
                subscribers
        );

        verifyNoInteractions(restockService);
    }

    @Test
    void receiveRestockShouldProcessValidMessage() {

        Long productId = 20L;
        List<Subscriber> subscribers = List.of();

        Map<String, Object> message = Map.of(
                "eventId", "event-202",
                "productId", productId,
                "productName", "Smartphone",
                "previousInStock", false,
                "currentInStock", true
        );

        when(subscriberProvider.getSubscribers(productId))
                .thenReturn(subscribers);

        consumer.receiveRestock(message);

        verify(subscriberProvider).getSubscribers(productId);

        verify(restockService).processRestock(
                "event-202",
                productId,
                "Smartphone",
                false,
                true,
                subscribers
        );

        verifyNoInteractions(priceDropService);
    }

    @Test
    void receivePriceDropShouldIgnoreInvalidMessage() {

        Map<String, Object> message = Map.of(
                "eventId", "event-303",
                "productId", 10L,
                "productName", "Laptop",
                "currentPrice", 45000.0,
                "currency", "INR"
        );

        consumer.receivePriceDrop(message);

        verifyNoInteractions(subscriberProvider);
        verifyNoInteractions(priceDropService);
        verifyNoInteractions(restockService);
    }

    @Test
    void receiveRestockShouldIgnoreInvalidMessage() {

        Map<String, Object> message = Map.of(
                "eventId", "event-404",
                "productId", 20L,
                "productName", "Smartphone",
                "previousInStock", false
        );

        consumer.receiveRestock(message);

        verifyNoInteractions(subscriberProvider);
        verifyNoInteractions(priceDropService);
        verifyNoInteractions(restockService);
    }

    @Test
    void receivePriceDropShouldHandleNullMessage() {

        consumer.receivePriceDrop(null);

        verifyNoInteractions(subscriberProvider);
        verifyNoInteractions(priceDropService);
        verifyNoInteractions(restockService);
    }

    @Test
    void receiveRestockShouldHandleNullMessage() {

        consumer.receiveRestock(null);

        verifyNoInteractions(subscriberProvider);
        verifyNoInteractions(restockService);
        verifyNoInteractions(priceDropService);
    }
}
