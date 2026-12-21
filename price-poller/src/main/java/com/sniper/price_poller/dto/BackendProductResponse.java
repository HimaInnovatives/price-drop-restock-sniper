package com.sniper.price_poller.dto;

import java.time.LocalDateTime;

public record BackendProductResponse(
        Long id,
        String name,
        String storeProductId,
        double currentPrice,
        boolean inStock,
        LocalDateTime lastCheckedAt
) {
}
