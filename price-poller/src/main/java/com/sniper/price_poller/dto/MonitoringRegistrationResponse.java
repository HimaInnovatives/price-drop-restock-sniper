package com.sniper.price_poller.dto;

public record MonitoringRegistrationResponse(
        Long productId,
        String store,
        String storeProductId,
        String productUrl
) {
}