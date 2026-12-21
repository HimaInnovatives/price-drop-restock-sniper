package com.sniper.price_poller.dto;

public record ProductUpdateRequest(
        double currentPrice,
        boolean inStock
) {
}
