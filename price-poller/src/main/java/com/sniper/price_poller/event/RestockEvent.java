
package com.sniper.price_poller.event;

import java.time.Instant;
import java.util.UUID;

public class RestockEvent {

    private String eventId;
    private String eventType;
    private Long productId;
    private String productName;
    private boolean previousInStock;
    private boolean currentInStock;
    private String eventTimestamp;

    public RestockEvent(Long productId, String productName) {

        this.eventId = UUID.randomUUID().toString();
        this.eventType = "RESTOCK";
        this.productId = productId;
        this.productName = productName;
        this.previousInStock = false;
        this.currentInStock = true;
        this.eventTimestamp = Instant.now().toString();
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public boolean isPreviousInStock() {
        return previousInStock;
    }

    public boolean isCurrentInStock() {
        return currentInStock;
    }

    public String getEventTimestamp() {
        return eventTimestamp;
    }
}
