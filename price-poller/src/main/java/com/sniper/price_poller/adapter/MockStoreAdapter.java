package com.sniper.price_poller.adapter;

import com.sniper.price_poller.client.MockStoreClient;
import com.sniper.price_poller.dto.ProductResponse;
import com.sniper.price_poller.dto.StoreProductResponse;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class MockStoreAdapter implements StoreAdapter {

    private static final String STORE_PRODUCT_PREFIX = "MOCK-STORE-";
    private static final String STORE_BASE_URL = "http://localhost:8081";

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

        if (productUrl == null || productUrl.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(productUrl);

            return "http".equalsIgnoreCase(uri.getScheme())
                    && "localhost".equalsIgnoreCase(uri.getHost())
                    && uri.getPort() == 8081
                    && uri.getPath() != null
                    && uri.getPath().matches("/store/products/[1-9][0-9]*")
                    && uri.getQuery() == null
                    && uri.getFragment() == null;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public StoreProductResponse resolveProduct(String productUrl) {

        if (!supports(productUrl)) {
            throw new IllegalArgumentException(
                    "Unsupported Mock Store product URL: " + productUrl
            );
        }

        URI uri = URI.create(productUrl);

        String numericId = uri.getPath()
                .substring("/store/products/".length());

        Long productId = Long.parseLong(numericId);

        ProductResponse product = mockStoreClient.getProduct(productId);

        return new StoreProductResponse(
                getStoreName(),
                STORE_PRODUCT_PREFIX + productId,
                productUrl,
                product.getName(),
                product.getPrice(),
                "INR",
                product.isInStock()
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
                STORE_BASE_URL + "/store/products/" + productId,
                product.getName(),
                product.getPrice(),
                "INR",
                product.isInStock()
        );
    }
}
