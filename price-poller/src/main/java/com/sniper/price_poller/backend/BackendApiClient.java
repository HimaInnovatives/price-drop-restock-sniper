package com.sniper.price_poller.backend;

import com.sniper.price_poller.dto.BackendProductResponse;
import com.sniper.price_poller.dto.ProductRegistrationRequest;
import com.sniper.price_poller.dto.ProductUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.Optional;

@Service
public class BackendApiClient {

    private static final Logger logger =
            LoggerFactory.getLogger(BackendApiClient.class);

    private final RestClient restClient;

    public BackendApiClient(
            RestClient.Builder builder,
            @Value("${backend.api.base-url}") String baseUrl) {

        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    public BackendProductResponse registerProduct(
            ProductRegistrationRequest request) {

        try {

            BackendProductResponse response = restClient.post()
                    .uri("/api/products")
                    .body(request)
                    .retrieve()
                    .body(BackendProductResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "Backend returned an empty registration response.");
            }

            logger.info(
                    "Product registered successfully: {}",
                    request.storeProductId()
            );

            return response;

        } catch (HttpClientErrorException.Conflict e) {

            logger.info(
                    "Product already exists. Looking up existing product: {}",
                    request.storeProductId()
            );

            return findExistingProduct(request.storeProductId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Product registration returned 409, but no existing "
                                    + "product was found for "
                                    + request.storeProductId()
                    ));

        } catch (RestClientException e) {

            logger.error(
                    "Failed to register product {}: {}",
                    request.storeProductId(),
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Backend product registration failed for "
                            + request.storeProductId(),
                    e
            );
        }
    }

    public Optional<BackendProductResponse> findExistingProduct(
            String storeProductId) {

        try {

            BackendProductResponse[] products = restClient.get()
                    .uri("/api/products")
                    .retrieve()
                    .body(BackendProductResponse[].class);

            if (products == null) {
                return Optional.empty();
            }

            return Arrays.stream(products)
                    .filter(product ->
                            storeProductId.equals(product.storeProductId()))
                    .findFirst();

        } catch (RestClientException e) {

            logger.error(
                    "Failed to fetch backend products: {}",
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Unable to fetch existing backend products.",
                    e
            );
        }
    }

    public void updateProduct(
            String storeProductId,
            ProductUpdateRequest request) {

        try {

            restClient.put()
                    .uri("/api/products/store/{storeProductId}",
                            storeProductId)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

            logger.info(
                    "Backend product updated successfully: {}",
                    storeProductId
            );

        } catch (RestClientException e) {

            logger.error(
                    "Failed to update product {}: {}",
                    storeProductId,
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Backend product update failed for "
                            + storeProductId,
                    e
            );
        }
    }
}
