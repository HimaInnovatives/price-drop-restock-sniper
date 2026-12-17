package com.sniper.price_poller.dto;

import java.time.Instant;

public record ProductObservationRequest(
        Long productId,
        String store,
        String storeProductId,
        String productUrl,
        double currentPrice,
        boolean inStock,
        Instant observedAt
) {
}