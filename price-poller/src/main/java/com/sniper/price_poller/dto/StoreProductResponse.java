package com.sniper.price_poller.dto;

public record StoreProductResponse(
        String store,
        String storeProductId,
        String productUrl,
        String name,
        double currentPrice,
        String currency,
        boolean inStock
) {
}
