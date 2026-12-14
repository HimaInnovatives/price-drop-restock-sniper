
package com.sniper.price_poller.service;


import com.sniper.price_poller.event.PriceDropEvent;
import com.sniper.price_poller.event.RestockEvent;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.sniper.price_poller.backend.BackendApiClient;
import com.sniper.price_poller.client.MockStoreClient;
import com.sniper.price_poller.dto.ProductResponse;
import com.sniper.price_poller.publisher.RabbitMQEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricePollingServiceTest {

    private MockStoreClient mockStoreClient;
    private BackendApiClient backendApiClient;
    private RabbitMQEventPublisher rabbitMQEventPublisher;
    private PricePollingService pricePollingService;

    private Logger logger;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {

        mockStoreClient = mock(MockStoreClient.class);
        backendApiClient = mock(BackendApiClient.class);
        rabbitMQEventPublisher = mock(RabbitMQEventPublisher.class);

        pricePollingService = new PricePollingService(
                mockStoreClient,
                backendApiClient,
                rabbitMQEventPublisher
        );

        logger = (Logger) LoggerFactory.getLogger(PricePollingService.class);

        logAppender = new ListAppender<>();
        logAppender.start();

        logger.addAppender(logAppender);
    }

    private ProductResponse createProduct(
            Long id, String name, double price, boolean inStock) {

        ProductResponse product = new ProductResponse();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setInStock(inStock);

        return product;
    }

    @Test
    void firstPollShouldStoreProduct() {

        ProductResponse product =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L)).thenReturn(product);

        pricePollingService.pollProduct(1L);

        verify(mockStoreClient).getProduct(1L);
        verifyNoInteractions(rabbitMQEventPublisher);

        assertTrue(logAppender.list.stream()
                .anyMatch(log -> log.getFormattedMessage()
                        .contains("First poll completed")));
    }


    @Test
    void firstPollShouldRegisterProductWithBackend() {

        ProductResponse product =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L)).thenReturn(product);

        pricePollingService.pollProduct(1L);

        verify(backendApiClient).registerProduct(
                argThat(request ->
                        request.name().equals("Laptop")
                                && request.storeProductId().equals("MOCK-STORE-1")
                                && request.currentPrice() == 50000
                                && request.inStock()
                )
        );

        verify(backendApiClient).updateProduct(
                eq("MOCK-STORE-1"),
                argThat(request ->
                        request.currentPrice() == 50000
                                && request.inStock()
                )
        );
    }


    @Test
    void repeatedPollShouldNotRegisterProductAgain() {

        ProductResponse firstProduct =
                createProduct(1L, "Laptop", 50000, true);

        ProductResponse secondProduct =
                createProduct(1L, "Laptop", 48000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(firstProduct)
                .thenReturn(secondProduct);

        pricePollingService.pollProduct(1L);
        pricePollingService.pollProduct(1L);

        verify(backendApiClient, times(1)).registerProduct(
                any(com.sniper.price_poller.dto.ProductRegistrationRequest.class)
        );

        verify(backendApiClient, times(2)).updateProduct(
                eq("MOCK-STORE-1"),
                any(com.sniper.price_poller.dto.ProductUpdateRequest.class)
        );

        verify(rabbitMQEventPublisher).publishPriceDrop(
                argThat(event ->
                        event.getPreviousPrice() == 50000
                                && event.getCurrentPrice() == 48000
                )
        );
    }

    @Test
    void shouldDetectPriceDrop() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 55000, true);

        ProductResponse newProduct =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenReturn(newProduct);

        pricePollingService.pollProduct(1L);
        pricePollingService.pollProduct(1L);

        assertTrue(logAppender.list.stream()
                .anyMatch(log -> log.getFormattedMessage()
                        .contains("PRICE DROP DETECTED!")));

        verify(rabbitMQEventPublisher).publishPriceDrop(
                argThat(event ->
                        event.getProductId().equals(1L)
                                && event.getPreviousPrice() == 55000
                                && event.getCurrentPrice() == 50000
                                && event.getEventType().equals("PRICE_DROP")
                )
        );

        verify(rabbitMQEventPublisher, never())
                .publishRestock(any());

        verify(mockStoreClient, times(2)).getProduct(1L);
    }

    @Test
    void shouldDetectRestock() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 50000, false);

        ProductResponse newProduct =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenReturn(newProduct);

        pricePollingService.pollProduct(1L);
        pricePollingService.pollProduct(1L);

        assertTrue(logAppender.list.stream()
                .anyMatch(log -> log.getFormattedMessage()
                        .contains("RESTOCK DETECTED!")));

        verify(rabbitMQEventPublisher).publishRestock(
                argThat(event ->
                        event.getProductId().equals(1L)
                                && !event.isPreviousInStock()
                                && event.isCurrentInStock()
                                && event.getEventType().equals("RESTOCK")
                )
        );

        verify(rabbitMQEventPublisher, never())
                .publishPriceDrop(any());

        verify(mockStoreClient, times(2)).getProduct(1L);
    }

    @Test
    void shouldNotDetectEventsWhenPriceAndStockAreUnchanged() {

        ProductResponse product =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L)).thenReturn(product);

        pricePollingService.pollProduct(1L);
        pricePollingService.pollProduct(1L);

        assertFalse(logAppender.list.stream()
                .anyMatch(log -> log.getFormattedMessage()
                        .contains("PRICE DROP DETECTED!")
                        || log.getFormattedMessage()
                        .contains("RESTOCK DETECTED!")));

        verifyNoInteractions(rabbitMQEventPublisher);
    }

    @Test
    void failedRequestShouldNotOverwritePreviousProduct() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 55000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenThrow(new RuntimeException("Mock Store unavailable"));

        pricePollingService.pollProduct(1L);

        assertThrows(RuntimeException.class,
                () -> pricePollingService.pollProduct(1L));

        Map<Long, ProductResponse> storedProducts =
                (Map<Long, ProductResponse>) ReflectionTestUtils.getField(
                        pricePollingService, "previousProducts");

        assertSame(oldProduct, storedProducts.get(1L));

        verifyNoInteractions(rabbitMQEventPublisher);
    }

    @Test
    void failedPriceDropPublishingShouldNotOverwritePreviousProduct() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 55000, true);

        ProductResponse newProduct =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenReturn(newProduct);

        doThrow(new RuntimeException("RabbitMQ unavailable"))
                .when(rabbitMQEventPublisher)
                .publishPriceDrop(any(PriceDropEvent.class));

        pricePollingService.pollProduct(1L);

        assertThrows(RuntimeException.class,
                () -> pricePollingService.pollProduct(1L));

        Map<Long, ProductResponse> storedProducts =
                (Map<Long, ProductResponse>) ReflectionTestUtils.getField(
                        pricePollingService, "previousProducts");

        assertSame(oldProduct, storedProducts.get(1L));
    }

    @Test
    void failedRestockPublishingShouldNotOverwritePreviousProduct() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 50000, false);

        ProductResponse newProduct =
                createProduct(1L, "Laptop", 50000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenReturn(newProduct);

        doThrow(new RuntimeException("RabbitMQ unavailable"))
                .when(rabbitMQEventPublisher)
                .publishRestock(any(RestockEvent.class));

        pricePollingService.pollProduct(1L);

        assertThrows(RuntimeException.class,
                () -> pricePollingService.pollProduct(1L));

        Map<Long, ProductResponse> storedProducts =
                (Map<Long, ProductResponse>) ReflectionTestUtils.getField(
                        pricePollingService, "previousProducts");

        assertSame(oldProduct, storedProducts.get(1L));
    }

    @Test
    void shouldNotDetectPriceDropWhenPriceIncreases() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 50000, true);

        ProductResponse newProduct =
                createProduct(1L, "Laptop", 55000, true);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenReturn(newProduct);

        pricePollingService.pollProduct(1L);
        pricePollingService.pollProduct(1L);

        verify(rabbitMQEventPublisher, never())
                .publishPriceDrop(any());

        verify(rabbitMQEventPublisher, never())
                .publishRestock(any());
    }

    @Test
    void shouldNotDetectRestockWhenProductGoesOutOfStock() {

        ProductResponse oldProduct =
                createProduct(1L, "Laptop", 50000, true);

        ProductResponse newProduct =
                createProduct(1L, "Laptop", 50000, false);

        when(mockStoreClient.getProduct(1L))
                .thenReturn(oldProduct)
                .thenReturn(newProduct);

        pricePollingService.pollProduct(1L);
        pricePollingService.pollProduct(1L);

        verify(rabbitMQEventPublisher, never())
                .publishRestock(any());

        verify(rabbitMQEventPublisher, never())
                .publishPriceDrop(any());
    }
}