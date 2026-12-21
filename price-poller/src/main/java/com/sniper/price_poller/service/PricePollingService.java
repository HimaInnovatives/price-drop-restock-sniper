package com.sniper.price_poller.service;

import com.sniper.price_poller.adapter.StoreAdapter;
import com.sniper.price_poller.backend.BackendApiClient;
import com.sniper.price_poller.dto.MonitoringRegistrationResponse;
import com.sniper.price_poller.dto.ProductObservationRequest;
import com.sniper.price_poller.dto.StoreProductResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.Objects;

import java.time.Instant;
import java.util.List;

@Service
public class PricePollingService {

    private static final Logger logger =
            LoggerFactory.getLogger(PricePollingService.class);

    private final BackendApiClient backendApiClient;
    private final List<StoreAdapter> storeAdapters;

    public PricePollingService(
            BackendApiClient backendApiClient,
            List<StoreAdapter> storeAdapters) {

        this.backendApiClient = backendApiClient;
        this.storeAdapters = storeAdapters;
    }

    public void pollActiveProducts() {

        logger.info("Fetching active monitoring registrations from Backend...");

        List<MonitoringRegistrationResponse> registrations =
                backendApiClient.getActiveMonitoringRegistrations();

        if (registrations.isEmpty()) {
            logger.info("No active monitoring registrations found.");
            return;
        }

        logger.info(
                "Starting polling for {} active registrations.",
                registrations.size()
        );

        for (MonitoringRegistrationResponse registration : registrations) {

            try {
                pollRegistration(registration);

            } catch (Exception e) {

                logger.error(
                        "Failed to poll Backend product ID {}: {}",
                        registration.productId(),
                        e.getMessage(),
                        e
                );
            }
        }

        logger.info("Active product polling completed.");
    }

    public void pollRegistration(
            MonitoringRegistrationResponse registration) {

        StoreAdapter adapter = storeAdapters.stream()
                .filter(candidate ->
                        candidate.supports(registration.productUrl()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No store adapter supports product URL: "
                                + registration.productUrl()
                ));

        StoreProductResponse product =
                adapter.resolveProduct(registration.productUrl());
validateListingIdentity(registration, adapter, product);

        ProductObservationRequest observation =
                new ProductObservationRequest(
                        registration.productId(),
                        product.store(),
                        product.storeProductId(),
                        product.productUrl(),
                        product.currentPrice(),
                        product.inStock(),
                        Instant.now()
                );

        backendApiClient.submitObservation(observation);

        logger.info(
                "Observation submitted | Backend product ID: {} | Store product ID: {} | Price: {} | In stock: {}",
                registration.productId(),
                product.storeProductId(),
                product.currentPrice(),
                product.inStock()
        );
    }
    private void validateListingIdentity(
            MonitoringRegistrationResponse registration,
            StoreAdapter adapter,
            StoreProductResponse product) {

        if (!Objects.equals(registration.store(), adapter.getStoreName())
                || !Objects.equals(registration.store(), product.store())
                || !Objects.equals(
                        registration.storeProductId(),
                        product.storeProductId())
                || !Objects.equals(
                        registration.productUrl(),
                        product.productUrl())) {

            throw new IllegalStateException(
                    "Retailer listing identity mismatch for Backend product ID: "
                            + registration.productId()
            );
        }
    }
}
