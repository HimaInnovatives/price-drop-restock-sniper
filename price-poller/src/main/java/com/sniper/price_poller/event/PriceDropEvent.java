
package com.sniper.price_poller.event;

import java.time.Instant;
import java.util.UUID;

public class PriceDropEvent {

    private String eventId;
    private String eventType;
    private Long productId;
    private String productName;
    private double previousPrice;
    private double currentPrice;
    private String currency;
    private String eventTimestamp;

    public PriceDropEvent(Long productId, String productName,
                          double previousPrice, double currentPrice) {

        this.eventId = UUID.randomUUID().toString();
        this.eventType = "PRICE_DROP";
        this.productId = productId;
        this.productName = productName;
        this.previousPrice = previousPrice;
        this.currentPrice = currentPrice;
        this.currency = "INR";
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

    public double getPreviousPrice() {
        return previousPrice;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public String getEventTimestamp() {
        return eventTimestamp;
    }
}
