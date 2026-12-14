package com.sniper.price_poller.service;

import com.sniper.price_poller.backend.BackendApiClient;
import com.sniper.price_poller.client.MockStoreClient;
import com.sniper.price_poller.dto.ProductRegistrationRequest;
import com.sniper.price_poller.dto.ProductResponse;
import com.sniper.price_poller.dto.ProductUpdateRequest;
import com.sniper.price_poller.event.PriceDropEvent;
import com.sniper.price_poller.event.RestockEvent;
import com.sniper.price_poller.publisher.RabbitMQEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PricePollingService {

    private static final Logger logger =
            LoggerFactory.getLogger(PricePollingService.class);

    private final MockStoreClient mockStoreClient;
    private final BackendApiClient backendApiClient;
    private final RabbitMQEventPublisher rabbitMQEventPublisher;

    private final Map<Long, ProductResponse> previousProducts =
            new ConcurrentHashMap<>();

    private final Set<String> registeredProducts =
            ConcurrentHashMap.newKeySet();

    public PricePollingService(
            MockStoreClient mockStoreClient,
            BackendApiClient backendApiClient,
            RabbitMQEventPublisher rabbitMQEventPublisher) {

        this.mockStoreClient = mockStoreClient;
        this.backendApiClient = backendApiClient;
        this.rabbitMQEventPublisher = rabbitMQEventPublisher;
    }

    public ProductResponse pollProduct(Long productId) {

        ProductResponse currentProduct =
                mockStoreClient.getProduct(productId);

        String storeProductId = "MOCK-STORE-" + productId;

        if (!registeredProducts.contains(storeProductId)) {

            ProductRegistrationRequest registrationRequest =
                    new ProductRegistrationRequest(
                            currentProduct.getName(),
                            storeProductId,
                            currentProduct.getPrice(),
                            currentProduct.isInStock()
                    );

            backendApiClient.registerProduct(registrationRequest);

            logger.info(
                    "Backend registration verified for product: {}",
                    storeProductId
            );
        }

        ProductUpdateRequest updateRequest =
                new ProductUpdateRequest(
                        currentProduct.getPrice(),
                        currentProduct.isInStock()
                );

        backendApiClient.updateProduct(storeProductId, updateRequest);

        registeredProducts.add(storeProductId);

        ProductResponse previousProduct =
                previousProducts.get(productId);

        logger.info(
                "STOCK DEBUG | Product: {} | Previous Stock: {} | Current Stock: {}",
                currentProduct.getName(),
                previousProduct == null ? "FIRST POLL" : previousProduct.isInStock(),
                currentProduct.isInStock()
        );

        if (previousProduct == null) {

            logger.info(
                    "First poll completed for product: {}",
                    currentProduct.getName()
            );

        } else {

            double previousPrice = previousProduct.getPrice();
            double currentPrice = currentProduct.getPrice();

            logger.info(
                    "Product: {} | Previous price: {} | Current price: {}",
                    currentProduct.getName(),
                    previousPrice,
                    currentPrice
            );

            if (currentPrice < previousPrice) {

                PriceDropEvent event = new PriceDropEvent(
                        currentProduct.getId(),
                        currentProduct.getName(),
                        previousPrice,
                        currentPrice
                );

                logger.info(
                        "PRICE DROP DETECTED! Product: {}, ID: {}, Old Price: {}, New Price: {}, Event Time: {}",
                        event.getProductName(),
                        event.getProductId(),
                        event.getPreviousPrice(),
                        event.getCurrentPrice(),
                        event.getEventTimestamp()
                );

                rabbitMQEventPublisher.publishPriceDrop(event);
            }

            if (!previousProduct.isInStock()
                    && currentProduct.isInStock()) {

                RestockEvent event = new RestockEvent(
                        currentProduct.getId(),
                        currentProduct.getName()
                );

                logger.info(
                        "RESTOCK DETECTED! Product: {}, ID: {}, Event Time: {}",
                        event.getProductName(),
                        event.getProductId(),
                        event.getEventTimestamp()
                );

                logger.info("RESTOCK PUBLISH STARTED for product: {}", event.getProductName());

                rabbitMQEventPublisher.publishRestock(event);

                logger.info("RESTOCK PUBLISH COMPLETED for product: {}", event.getProductName());
            }
        }

        previousProducts.put(productId, currentProduct);

        return currentProduct;
    }
}
