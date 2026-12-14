package com.sniper.notification.service;

import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProcessedEventTracker {

    private final Set<String> processedEventIds =
            ConcurrentHashMap.newKeySet();

    public boolean isNewEvent(String eventId) {

        if (eventId == null || eventId.isBlank()) {
            return false;
        }

        return processedEventIds.add(eventId);
    }
}
