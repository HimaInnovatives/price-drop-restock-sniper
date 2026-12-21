
package com.sniper.price_poller.backend;

import com.sniper.price_poller.config.HttpRetryExecutor;
import com.sniper.price_poller.dto.MonitoringRegistrationResponse;
import com.sniper.price_poller.dto.ProductObservationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class BackendApiClientTest {

    private BackendApiClient backendApiClient;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder();

        server = MockRestServiceServer.bindTo(builder).build();

        HttpRetryExecutor retryExecutor =
                new HttpRetryExecutor(3, Duration.ZERO);

        backendApiClient = new BackendApiClient(
                builder,
                retryExecutor,
                "http://localhost:8080",
                "test-service-key"
        );
    }

    @Test
    void shouldFetchActiveRegistrationsFromDirectJsonArray() {

        String responseJson = """
                [
                    {
                        "productId": 3,
                        "store": "MOCK_STORE",
                        "storeProductId": "MOCK-STORE-1",
                        "productUrl": "http://localhost:8081/store/products/1"
                    }
                ]
                """;

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/monitoring/registrations"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Internal-Service-Key", "test-service-key"))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        List<MonitoringRegistrationResponse> registrations =
                backendApiClient.getActiveMonitoringRegistrations();

        assertEquals(1, registrations.size());
        assertEquals(3L, registrations.get(0).productId());
        assertEquals("MOCK_STORE", registrations.get(0).store());
        assertEquals("MOCK-STORE-1", registrations.get(0).storeProductId());
        assertEquals(
                "http://localhost:8081/store/products/1",
                registrations.get(0).productUrl()
        );

        server.verify();
    }

    @Test
    void shouldReturnEmptyListWhenNoActiveRegistrationsExist() {

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/monitoring/registrations"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Internal-Service-Key", "test-service-key"))
                .andRespond(withSuccess(
                        "[]",
                        MediaType.APPLICATION_JSON
                ));

        List<MonitoringRegistrationResponse> registrations =
                backendApiClient.getActiveMonitoringRegistrations();

        assertTrue(registrations.isEmpty());

        server.verify();
    }

    @Test
    void shouldThrowExceptionWhenFetchingRegistrationsFails() {

        for (int attempt = 0; attempt < 3; attempt++) {

            server.expect(requestTo(
                            "http://localhost:8080/api/internal/monitoring/registrations"
                    ))
                    .andExpect(method(HttpMethod.GET))
                    .andExpect(header(
                            "X-Internal-Service-Key",
                            "test-service-key"
                    ))
                    .andRespond(withServerError());
        }

        assertThrows(
                IllegalStateException.class,
                () -> backendApiClient.getActiveMonitoringRegistrations()
        );

        server.verify();
    }

    @Test
    void shouldRetryRegistrationRequestAfterServerError() {

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/monitoring/registrations"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/monitoring/registrations"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[]",
                        MediaType.APPLICATION_JSON
                ));

        List<MonitoringRegistrationResponse> registrations =
                backendApiClient.getActiveMonitoringRegistrations();

        assertTrue(registrations.isEmpty());

        server.verify();
    }

    @Test
    void shouldSubmitProductObservationSuccessfully() {

        Instant observedAt = Instant.parse("2026-12-17T07:30:00Z");

        ProductObservationRequest request =
                new ProductObservationRequest(
                        3L,
                        "MOCK_STORE",
                        "MOCK-STORE-1",
                        "http://localhost:8081/store/products/1",
                        new BigDecimal("48000.00"),
                        true,
                        observedAt
                );

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/products/observations"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Service-Key", "test-service-key"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(content().json("""
                        {
                            "productId": 3,
                            "store": "MOCK_STORE",
                            "storeProductId": "MOCK-STORE-1",
                            "productUrl": "http://localhost:8081/store/products/1",
                            "currentPrice": 48000.00,
                            "inStock": true,
                            "observedAt": "2026-12-17T07:30:00Z"
                        }
                        """))
                .andRespond(withSuccess());

        assertDoesNotThrow(() ->
                backendApiClient.submitObservation(request)
        );

        server.verify();
    }

    @Test
    void shouldRetryObservationAfterServerErrorWithSamePayload() {

        Instant observedAt = Instant.parse("2026-12-17T07:30:00Z");

        ProductObservationRequest request =
                new ProductObservationRequest(
                        3L,
                        "MOCK_STORE",
                        "MOCK-STORE-1",
                        "http://localhost:8081/store/products/1",
                        new BigDecimal("48000.00"),
                        true,
                        observedAt
                );

        String expectedPayload = """
                {
                    "productId": 3,
                    "store": "MOCK_STORE",
                    "storeProductId": "MOCK-STORE-1",
                    "productUrl": "http://localhost:8081/store/products/1",
                    "currentPrice": 48000.00,
                    "inStock": true,
                    "observedAt": "2026-12-17T07:30:00Z"
                }
                """;

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/products/observations"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Service-Key", "test-service-key"))
                .andExpect(content().json(expectedPayload))
                .andRespond(withServerError());

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/products/observations"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Service-Key", "test-service-key"))
                .andExpect(content().json(expectedPayload))
                .andRespond(withSuccess());

        assertDoesNotThrow(() ->
                backendApiClient.submitObservation(request)
        );

        assertEquals(
                Instant.parse("2026-12-17T07:30:00Z"),
                request.observedAt()
        );

        server.verify();
    }

    @Test
    void shouldNotRetryObservationAfterClientError() {

        ProductObservationRequest request =
                new ProductObservationRequest(
                        3L,
                        "MOCK_STORE",
                        "MOCK-STORE-1",
                        "http://localhost:8081/store/products/1",
                        new BigDecimal("48000.00"),
                        true,
                        Instant.parse("2026-12-17T07:30:00Z")
                );

        server.expect(requestTo(
                        "http://localhost:8080/api/internal/products/observations"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Service-Key", "test-service-key"))
                .andRespond(withBadRequest());

        assertThrows(
                IllegalStateException.class,
                () -> backendApiClient.submitObservation(request)
        );

        server.verify();
    }
    @Test
    void shouldRejectMissingInternalServiceKey() {

        assertThrows(
                IllegalStateException.class,
                () -> new BackendApiClient(
                        RestClient.builder(),
                        new HttpRetryExecutor(3, Duration.ZERO),
                        "http://localhost:8080",
                        null
                )
        );
    }
    @Test
    void shouldRejectBlankInternalServiceKey() {

        assertThrows(
                IllegalStateException.class,
                () -> new BackendApiClient(
                        RestClient.builder(),
                        new HttpRetryExecutor(3, Duration.ZERO),
                        "http://localhost:8080",
                        "   "
                )
        );
    }
}
