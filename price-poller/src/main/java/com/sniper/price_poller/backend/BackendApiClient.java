package com.sniper.price_poller.backend;

import com.sniper.price_poller.dto.MonitoringRegistrationResponse;
import com.sniper.price_poller.dto.ProductObservationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;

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

    public List<MonitoringRegistrationResponse>
    getActiveMonitoringRegistrations() {

        try {

            MonitoringRegistrationResponse[] registrations =
                    restClient.get()
                            .uri("/api/internal/monitoring/registrations")
                            .retrieve()
                            .body(MonitoringRegistrationResponse[].class);

            if (registrations == null) {
                return List.of();
            }

            logger.info(
                    "Fetched {} active monitoring registrations from Backend.",
                    registrations.length
            );

            return Arrays.asList(registrations);

        } catch (RestClientException e) {

            logger.error(
                    "Failed to fetch monitoring registrations: {}",
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Unable to fetch active monitoring registrations.",
                    e
            );
        }
    }

    public void submitObservation(ProductObservationRequest request) {

        try {

            restClient.post()
                    .uri("/api/internal/products/observations")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

            logger.info(
                    "Product observation submitted successfully. Backend product ID: {}",
                    request.productId()
            );

        } catch (RestClientException e) {

            logger.error(
                    "Failed to submit observation for Backend product ID {}: {}",
                    request.productId(),
                    e.getMessage()
            );

            throw new IllegalStateException(
                    "Backend observation submission failed for product ID "
                            + request.productId(),
                    e
            );
        }
    }
}
