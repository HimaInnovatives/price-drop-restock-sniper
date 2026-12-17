package com.sniper.price_poller.adapter;

import com.sniper.price_poller.client.MockStoreClient;
import com.sniper.price_poller.dto.ProductResponse;
import com.sniper.price_poller.dto.StoreProductResponse;
import org.springframework.stereotype.Component;

@Component
public class MockStoreAdapter implements StoreAdapter {

    private static final String STORE_PRODUCT_PREFIX = "MOCK-STORE-";

    private final MockStoreClient mockStoreClient;

    public MockStoreAdapter(MockStoreClient mockStoreClient) {
        this.mockStoreClient = mockStoreClient;
    }

    @Override
    public String getStoreName() {
        return "MOCK_STORE";
    }

    @Override
    public boolean supports(String productUrl) {
        return false;
    }

    @Override
    public StoreProductResponse resolveProduct(String productUrl) {
        throw new UnsupportedOperationException(
                "Mock Store URL resolution is not implemented yet."
        );
    }

    @Override
    public StoreProductResponse fetchProduct(String storeProductId) {

        if (storeProductId == null || storeProductId.isBlank()) {
            throw new IllegalArgumentException(
                    "Store product ID cannot be empty."
            );
        }

        String numericId = storeProductId.startsWith(STORE_PRODUCT_PREFIX)
                ? storeProductId.substring(STORE_PRODUCT_PREFIX.length())
                : storeProductId;

        Long productId;

        try {
            productId = Long.parseLong(numericId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid Mock Store product ID: " + storeProductId,
                    e
            );
        }

        ProductResponse product = mockStoreClient.getProduct(productId);

        return new StoreProductResponse(
                getStoreName(),
                storeProductId,
                null,
                product.getName(),
                product.getPrice(),
                "INR",
                product.isInStock()
        );
    }
}
