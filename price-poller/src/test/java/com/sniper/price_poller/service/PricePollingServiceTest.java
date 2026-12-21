
package com.sniper.price_poller.service;

import com.sniper.price_poller.adapter.StoreAdapter;
import com.sniper.price_poller.backend.BackendApiClient;
import com.sniper.price_poller.dto.MonitoringRegistrationResponse;
import com.sniper.price_poller.dto.ProductObservationRequest;
import com.sniper.price_poller.dto.StoreProductResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricePollingServiceTest {

    private BackendApiClient backendApiClient;
    private StoreAdapter storeAdapter;
    private PricePollingService pricePollingService;

    @BeforeEach
    void setUp() {
        backendApiClient = mock(BackendApiClient.class);
        storeAdapter = mock(StoreAdapter.class);

        when(storeAdapter.getStoreName()).thenReturn("MOCK_STORE");

        pricePollingService = new PricePollingService(
                backendApiClient,
                List.of(storeAdapter)
        );
    }

    private MonitoringRegistrationResponse createRegistration(
            Long productId, String productUrl) {

        return new MonitoringRegistrationResponse(
                productId,
                "MOCK_STORE",
                "MOCK-STORE-1",
                productUrl
        );
    }

    private StoreProductResponse createStoreProduct(
            String price, boolean inStock) {

        return new StoreProductResponse(
                "MOCK_STORE",
                "MOCK-STORE-1",
                "http://localhost:8081/store/products/1",
                "Laptop",
                new BigDecimal(price),
                "INR",
                inStock
        );
    }

    @Test
    void shouldFetchActiveRegistrationsFromBackend() {

        when(backendApiClient.getActiveMonitoringRegistrations())
                .thenReturn(List.of());

        pricePollingService.pollActiveProducts();

        verify(backendApiClient).getActiveMonitoringRegistrations();
        verifyNoInteractions(storeAdapter);
    }

    @Test
    void shouldSubmitObservationUsingBackendProductId() {

        String url = "http://localhost:8081/store/products/1";

        MonitoringRegistrationResponse registration =
                createRegistration(3L, url);

        StoreProductResponse product =
                createStoreProduct("48000.00", true);

        when(storeAdapter.supports(url)).thenReturn(true);
        when(storeAdapter.resolveProduct(url)).thenReturn(product);

        when(backendApiClient.getActiveMonitoringRegistrations())
                .thenReturn(List.of(registration));

        pricePollingService.pollActiveProducts();

        ArgumentCaptor<ProductObservationRequest> captor =
                ArgumentCaptor.forClass(ProductObservationRequest.class);

        verify(backendApiClient).submitObservation(captor.capture());

        ProductObservationRequest observation = captor.getValue();

        assertEquals(3L, observation.productId());
        assertEquals("MOCK_STORE", observation.store());
        assertEquals("MOCK-STORE-1", observation.storeProductId());
        assertEquals(url, observation.productUrl());
        assertEquals(new BigDecimal("48000.00"), observation.currentPrice());
        assertTrue(observation.inStock());
        assertNotNull(observation.observedAt());

        verify(storeAdapter).resolveProduct(url);
    }

    @Test
    void shouldSubmitOutOfStockObservation() {

        String url = "http://localhost:8081/store/products/1";

        when(storeAdapter.supports(url)).thenReturn(true);
        when(storeAdapter.resolveProduct(url))
                .thenReturn(createStoreProduct("50000.00", false));

        pricePollingService.pollRegistration(
                createRegistration(3L, url)
        );

        ArgumentCaptor<ProductObservationRequest> captor =
                ArgumentCaptor.forClass(ProductObservationRequest.class);

        verify(backendApiClient).submitObservation(captor.capture());

        assertFalse(captor.getValue().inStock());
        assertEquals(
                new BigDecimal("50000.00"),
                captor.getValue().currentPrice()
        );
    }

    @Test
    void shouldNotSubmitObservationWhenUrlIsUnsupported() {

        String url = "https://example.com/product/1";

        when(storeAdapter.supports(url)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> pricePollingService.pollRegistration(
                        createRegistration(3L, url)
                )
        );

        verify(backendApiClient, never()).submitObservation(any());
    }

    @Test
    void shouldContinuePollingWhenOneRegistrationFails() {

        String firstUrl = "http://localhost:8081/store/products/1";
        String secondUrl = "http://localhost:8081/store/products/2";

        MonitoringRegistrationResponse first =
                createRegistration(3L, firstUrl);

        MonitoringRegistrationResponse second =
                new MonitoringRegistrationResponse(
                        4L,
                        "MOCK_STORE",
                        "MOCK-STORE-2",
                        secondUrl
                );

        StoreProductResponse secondProduct =
                new StoreProductResponse(
                        "MOCK_STORE",
                        "MOCK-STORE-2",
                        secondUrl,
                        "Mobile",
                        new BigDecimal("25000.00"),
                        "INR",
                        true
                );

        when(backendApiClient.getActiveMonitoringRegistrations())
                .thenReturn(List.of(first, second));

        when(storeAdapter.supports(firstUrl)).thenReturn(true);
        when(storeAdapter.supports(secondUrl)).thenReturn(true);

        when(storeAdapter.resolveProduct(firstUrl))
                .thenThrow(new RuntimeException("Mock Store unavailable"));

        when(storeAdapter.resolveProduct(secondUrl))
                .thenReturn(secondProduct);

        pricePollingService.pollActiveProducts();

        verify(backendApiClient).submitObservation(
                argThat(observation ->
                        observation.productId().equals(4L)
                                && observation.storeProductId().equals("MOCK-STORE-2")
                )
        );

        verify(backendApiClient, times(1)).submitObservation(any());
    }

    @Test
    void shouldSubmitEachActiveRegistration() {

        String firstUrl = "http://localhost:8081/store/products/1";
        String secondUrl = "http://localhost:8081/store/products/2";

        MonitoringRegistrationResponse first =
                createRegistration(3L, firstUrl);

        MonitoringRegistrationResponse second =
                new MonitoringRegistrationResponse(
                        4L,
                        "MOCK_STORE",
                        "MOCK-STORE-2",
                        secondUrl
                );

        StoreProductResponse firstProduct =
                createStoreProduct("30000.00", true);

        StoreProductResponse secondProduct =
                new StoreProductResponse(
                        "MOCK_STORE",
                        "MOCK-STORE-2",
                        secondUrl,
                        "Mobile",
                        new BigDecimal("25000.00"),
                        "INR",
                        true
                );

        when(backendApiClient.getActiveMonitoringRegistrations())
                .thenReturn(List.of(first, second));

        when(storeAdapter.supports(anyString())).thenReturn(true);

        when(storeAdapter.resolveProduct(firstUrl))
                .thenReturn(firstProduct);

        when(storeAdapter.resolveProduct(secondUrl))
                .thenReturn(secondProduct);

        pricePollingService.pollActiveProducts();

        verify(backendApiClient, times(2)).submitObservation(any());
        verify(storeAdapter).resolveProduct(firstUrl);
        verify(storeAdapter).resolveProduct(secondUrl);
    }

    @Test
    void shouldPreserveDistinctRetailerListingIdentityForMultipleProducts() {

        String firstUrl = "http://localhost:8081/store/products/1";
        String secondUrl = "http://localhost:8081/store/products/2";

        MonitoringRegistrationResponse first =
                new MonitoringRegistrationResponse(
                        3L, "MOCK_STORE", "MOCK-STORE-1", firstUrl
                );

        MonitoringRegistrationResponse second =
                new MonitoringRegistrationResponse(
                        4L, "MOCK_STORE", "MOCK-STORE-2", secondUrl
                );

        StoreProductResponse firstProduct =
                new StoreProductResponse(
                        "MOCK_STORE", "MOCK-STORE-1", firstUrl,
                        "Laptop", new BigDecimal("55000.00"), "INR", true
                );

        StoreProductResponse secondProduct =
                new StoreProductResponse(
                        "MOCK_STORE", "MOCK-STORE-2", secondUrl,
                        "Mobile", new BigDecimal("25000.00"), "INR", false
                );

        when(backendApiClient.getActiveMonitoringRegistrations())
                .thenReturn(List.of(first, second));

        when(storeAdapter.supports(anyString())).thenReturn(true);

        when(storeAdapter.resolveProduct(firstUrl)).thenReturn(firstProduct);
        when(storeAdapter.resolveProduct(secondUrl)).thenReturn(secondProduct);

        pricePollingService.pollActiveProducts();

        ArgumentCaptor<ProductObservationRequest> captor =
                ArgumentCaptor.forClass(ProductObservationRequest.class);

        verify(backendApiClient, times(2)).submitObservation(captor.capture());

        List<ProductObservationRequest> observations = captor.getAllValues();

        ProductObservationRequest firstObservation = observations.get(0);
        ProductObservationRequest secondObservation = observations.get(1);

        assertEquals(3L, firstObservation.productId());
        assertEquals("MOCK-STORE-1", firstObservation.storeProductId());
        assertEquals(firstUrl, firstObservation.productUrl());
        assertEquals(new BigDecimal("55000.00"), firstObservation.currentPrice());
        assertTrue(firstObservation.inStock());

        assertEquals(4L, secondObservation.productId());
        assertEquals("MOCK-STORE-2", secondObservation.storeProductId());
        assertEquals(secondUrl, secondObservation.productUrl());
        assertEquals(new BigDecimal("25000.00"), secondObservation.currentPrice());
        assertFalse(secondObservation.inStock());
    }

    @Test
    void shouldRejectMismatchedRetailerListingIdentity() {

        String url = "http://localhost:8081/store/products/2";

        MonitoringRegistrationResponse registration =
                new MonitoringRegistrationResponse(
                        4L,
                        "MOCK_STORE",
                        "MOCK-STORE-2",
                        url
                );

        StoreProductResponse incorrectProduct =
                new StoreProductResponse(
                        "MOCK_STORE",
                        "MOCK-STORE-1",
                        url,
                        "Laptop",
                        new BigDecimal("55000.00"),
                        "INR",
                        true
                );

        when(storeAdapter.supports(url)).thenReturn(true);
        when(storeAdapter.resolveProduct(url)).thenReturn(incorrectProduct);

        assertThrows(
                IllegalStateException.class,
                () -> pricePollingService.pollRegistration(registration)
        );

        verify(backendApiClient, never()).submitObservation(any());
    }
}
