package com.sniper.notification.consumer;

import com.sniper.notification.model.Subscriber;
import com.sniper.notification.provider.MockSubscriberProvider;
import com.sniper.notification.service.PriceDropProcessingService;
import com.sniper.notification.service.RestockProcessingService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private MockSubscriberProvider subscriberProvider;

    @Mock
    private PriceDropProcessingService priceDropService;

    @Mock
    private RestockProcessingService restockService;

    @InjectMocks
    private NotificationConsumer consumer;

    @Test
    void validPriceDropEventShouldBeProcessed() {

        List<Subscriber> subscribers = List.of();

        when(subscriberProvider.getSubscribers(101L))
                .thenReturn(subscribers);

        Map<String, Object> message = Map.of(
                "eventId", "PRICE-101",
                "productId", 101L,
                "productName", "Test Product",
                "currentPrice", 400.0,
                "currency", "INR"
        );

        consumer.receivePriceDrop(message);

        verify(subscriberProvider).getSubscribers(101L);

        verify(priceDropService).processPriceDrop(
                "PRICE-101",
                101L,
                "Test Product",
                400.0,
                "INR",
                subscribers
        );

        verifyNoInteractions(restockService);
    }

    @Test
    void validRestockEventShouldBeProcessed() {

        List<Subscriber> subscribers = List.of();

        when(subscriberProvider.getSubscribers(102L))
                .thenReturn(subscribers);

        Map<String, Object> message = Map.of(
                "eventId", "RESTOCK-102",
                "productId", 102L,
                "productName", "Test Product",
                "previousInStock", false,
                "currentInStock", true
        );

        consumer.receiveRestock(message);

        verify(subscriberProvider).getSubscribers(102L);

        verify(restockService).processRestock(
                "RESTOCK-102",
                102L,
                "Test Product",
                false,
                true,
                subscribers
        );

        verifyNoInteractions(priceDropService);
    }

    @Test
    void invalidPriceDropEventShouldBeRejected() {

        Map<String, Object> message = Map.of(
                "productId", 101L,
                "currentPrice", 400.0
        );

        consumer.receivePriceDrop(message);

        verifyNoInteractions(subscriberProvider);
        verifyNoInteractions(priceDropService);
    }

    @Test
    void invalidRestockEventShouldBeRejected() {

        Map<String, Object> message = Map.of(
                "eventId", "RESTOCK-103",
                "productId", 103L,
                "previousInStock", false
        );

        consumer.receiveRestock(message);

        verifyNoInteractions(subscriberProvider);
        verifyNoInteractions(restockService);
    }
}
