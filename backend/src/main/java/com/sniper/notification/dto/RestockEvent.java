package com.sniper.notification.dto;

import java.time.Instant;

public class RestockEvent {

    private String eventId;
    private String eventType;
    private Long productId;
    private String productName;
    private Boolean previousInStock;
    private Boolean currentInStock;
    private Instant eventTimestamp;

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Boolean getPreviousInStock() { return previousInStock; }
    public void setPreviousInStock(Boolean previousInStock) { this.previousInStock = previousInStock; }

    public Boolean getCurrentInStock() { return currentInStock; }
    public void setCurrentInStock(Boolean currentInStock) { this.currentInStock = currentInStock; }

    public Instant getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
}
