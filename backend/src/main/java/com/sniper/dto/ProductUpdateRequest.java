package com.sniper.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ProductUpdateRequest {

    @NotNull(message = "Product price is required")
    @DecimalMin(value = "0.00", inclusive = false,
            message = "Price must be greater than zero")
    @Digits(integer = 8, fraction = 2,
            message = "Price must have at most 8 whole-number digits and 2 decimal places")
    private BigDecimal currentPrice;

    @NotNull(message = "Stock status is required")
    private Boolean inStock;

    public ProductUpdateRequest() {
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public void setInStock(Boolean inStock) {
        this.inStock = inStock;
    }
}
