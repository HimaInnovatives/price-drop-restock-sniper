package com.sniper.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    @Pattern(
            regexp = "^[\\p{L}\\p{N}][\\p{L}\\p{N} .&'()+,_/-]*$",
            message = "Product name contains invalid characters"
    )
    private String name;

    @Size(max = 150, message = "Store product ID cannot exceed 150 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9_-]+$",
            message = "Store product ID can contain only letters, numbers, hyphens and underscores"
    )
    private String storeProductId;

    @NotNull(message = "Product price is required")
    @DecimalMin(value = "0.00", inclusive = false,
            message = "Price must be greater than zero")
    @Digits(integer = 8, fraction = 2,
            message = "Price must have at most 8 whole-number digits and 2 decimal places")
    private BigDecimal currentPrice;

    @NotNull(message = "Stock status is required")
    private Boolean inStock;

    public ProductRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStoreProductId() {
        return storeProductId;
    }

    public void setStoreProductId(String storeProductId) {
        this.storeProductId = storeProductId;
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
