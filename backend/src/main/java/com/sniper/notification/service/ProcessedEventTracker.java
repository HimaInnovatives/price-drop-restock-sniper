package com.sniper.notification.service;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProcessedEventTracker {

    private final Set<String> processedEventIds =
            ConcurrentHashMap.newKeySet();

    private final Set<String> processedDeliveryKeys =
            ConcurrentHashMap.newKeySet();

    public boolean isNewEvent(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            return false;
        }
        return processedEventIds.add(eventId);
    }

    public boolean isNewDelivery(
            String eventId, String userId, String channel) {

        if (eventId == null || eventId.isBlank()
                || userId == null || userId.isBlank()
                || channel == null || channel.isBlank()) {
            return false;
        }

        String deliveryKey = eventId + ":" + userId + ":" + channel;
        return processedDeliveryKeys.add(deliveryKey);
    }

    public void markDeliveryFailed(
            String eventId, String userId, String channel) {

        if (eventId == null || eventId.isBlank()
                || userId == null || userId.isBlank()
                || channel == null || channel.isBlank()) {
            return;
        }

        String deliveryKey = eventId + ":" + userId + ":" + channel;
        processedDeliveryKeys.remove(deliveryKey);
    }
}
