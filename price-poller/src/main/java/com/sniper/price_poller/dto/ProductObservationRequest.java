
package com.sniper.price_poller.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductObservationRequest(
        Long productId,
        String store,
        String storeProductId,
        String productUrl,
        BigDecimal currentPrice,
        boolean inStock,
        Instant observedAt
) {
}
