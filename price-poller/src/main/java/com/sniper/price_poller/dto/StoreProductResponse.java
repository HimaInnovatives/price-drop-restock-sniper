
package com.sniper.price_poller.dto;

import java.math.BigDecimal;

public record StoreProductResponse(
        String store,
        String storeProductId,
        String productUrl,
        String name,
        BigDecimal currentPrice,
        String currency,
        boolean inStock
) {
}
