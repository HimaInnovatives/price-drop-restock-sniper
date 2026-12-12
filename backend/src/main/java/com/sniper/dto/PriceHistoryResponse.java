package com.sniper.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceHistoryResponse {

    private Long id;
    private Long productId;
    private BigDecimal price;
    private Boolean inStock;
    private LocalDateTime checkedAt;

    public PriceHistoryResponse() {
    }

    public PriceHistoryResponse(
            Long id,
            Long productId,
            BigDecimal price,
            Boolean inStock,
            LocalDateTime checkedAt) {

        this.id = id;
        this.productId = productId;
        this.price = price;
        this.inStock = inStock;
        this.checkedAt = checkedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
}