package com.sniper.price_poller.dto;

public record ProductRegistrationRequest(
        String name,
        String storeProductId,
        double currentPrice,
        boolean inStock
) {
}
