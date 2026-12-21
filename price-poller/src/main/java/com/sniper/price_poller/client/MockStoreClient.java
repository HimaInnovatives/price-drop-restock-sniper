
package com.sniper.price_poller.client;

import com.sniper.price_poller.config.HttpRetryExecutor;
import com.sniper.price_poller.dto.ProductResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class MockStoreClient {

    private static final Logger logger =
            LoggerFactory.getLogger(MockStoreClient.class);

    private final RestClient restClient;
    private final HttpRetryExecutor retryExecutor;

    public MockStoreClient(
            RestClient.Builder builder,
            HttpRetryExecutor retryExecutor,
            @Value("${mock.store.base-url}") String baseUrl) {

        this.retryExecutor = retryExecutor;

        this.restClient = builder.clone()
                .baseUrl(baseUrl)
                .build();
    }

    public ProductResponse getProduct(Long productId) {

        try {

            return retryExecutor.execute(
                    "Fetching Mock Store product ID " + productId,
                    () -> {

                        ProductResponse product = restClient.get()
                                .uri("/store/products/{id}", productId)
                                .retrieve()
                                .body(ProductResponse.class);

                        if (product == null) {
                            throw new IllegalStateException(
                                    "Mock Store returned an empty response for product ID: "
                                            + productId);
                        }

                        return product;
                    }
            );

        } catch (RestClientException e) {

            logger.error(
                    "Failed to fetch product ID {} from Mock Store: {}",
                    productId,
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Unable to fetch product ID " + productId
                            + " from Mock Store.",
                    e
            );
        }
    }
}
