
package com.sniper.price_poller.adapter;

import com.sniper.price_poller.client.MockStoreClient;
import com.sniper.price_poller.dto.ProductResponse;
import com.sniper.price_poller.dto.StoreProductResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MockStoreAdapterTest {

    private MockStoreClient mockStoreClient;
    private MockStoreAdapter adapter;

    @BeforeEach
    void setUp() {
        mockStoreClient = mock(MockStoreClient.class);
        adapter = new MockStoreAdapter(mockStoreClient);
    }

    @Test
    void shouldReturnCorrectStoreName() {
        assertEquals("MOCK_STORE", adapter.getStoreName());
    }

    @Test
    void shouldSupportValidMockStoreUrl() {
        assertTrue(adapter.supports(
                "http://localhost:8081/store/products/1"
        ));
    }

    @Test
    void shouldRejectUnsupportedUrls() {
        assertFalse(adapter.supports(null));
        assertFalse(adapter.supports(""));
        assertFalse(adapter.supports(
                "https://localhost:8081/store/products/1"
        ));
        assertFalse(adapter.supports(
                "http://localhost:8080/store/products/1"
        ));
        assertFalse(adapter.supports(
                "http://localhost:8081/store/products/0"
        ));
        assertFalse(adapter.supports(
                "http://localhost:8081/store/products/abc"
        ));
        assertFalse(adapter.supports(
                "http://localhost:8081/store/products/1?test=true"
        ));
    }

    @Test
    void shouldResolveProductFromValidUrl() {
        ProductResponse product = createProduct(
                1L, "Laptop", "55000.00", true
        );

        when(mockStoreClient.getProduct(1L)).thenReturn(product);

        StoreProductResponse response = adapter.resolveProduct(
                "http://localhost:8081/store/products/1"
        );

        assertEquals("MOCK_STORE", response.store());
        assertEquals("MOCK-STORE-1", response.storeProductId());
        assertEquals(
                "http://localhost:8081/store/products/1",
                response.productUrl()
        );
        assertEquals("Laptop", response.name());
        assertEquals(new BigDecimal("55000.00"), response.currentPrice());
        assertEquals("INR", response.currency());
        assertTrue(response.inStock());

        verify(mockStoreClient).getProduct(1L);
    }

    @Test
    void shouldRejectInvalidUrlDuringProductResolution() {
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.resolveProduct(
                        "http://localhost:8081/store/products/abc"
                )
        );

        verifyNoInteractions(mockStoreClient);
    }

    @Test
    void shouldFetchProductUsingPrefixedStoreProductId() {
        ProductResponse product = createProduct(
                2L, "Mobile", "25000.00", true
        );

        when(mockStoreClient.getProduct(2L)).thenReturn(product);

        StoreProductResponse response =
                adapter.fetchProduct("MOCK-STORE-2");

        assertEquals("MOCK_STORE", response.store());
        assertEquals("MOCK-STORE-2", response.storeProductId());
        assertEquals(
                "http://localhost:8081/store/products/2",
                response.productUrl()
        );
        assertEquals("Mobile", response.name());
        assertEquals(new BigDecimal("25000.00"), response.currentPrice());
        assertEquals("INR", response.currency());
        assertTrue(response.inStock());

        verify(mockStoreClient).getProduct(2L);
    }

    @Test
    void shouldFetchProductUsingNumericId() {
        ProductResponse product = createProduct(
                3L, "Headphones", "2000.00", false
        );

        when(mockStoreClient.getProduct(3L)).thenReturn(product);

        StoreProductResponse response = adapter.fetchProduct("3");

        assertEquals("3", response.storeProductId());
        assertEquals("Headphones", response.name());
        assertEquals(new BigDecimal("2000.00"), response.currentPrice());
        assertFalse(response.inStock());

        verify(mockStoreClient).getProduct(3L);
    }

    @Test
    void shouldRejectInvalidStoreProductId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.fetchProduct("INVALID-ID")
        );

        verifyNoInteractions(mockStoreClient);
    }

    @Test
    void shouldRejectEmptyStoreProductId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.fetchProduct(" ")
        );

        verifyNoInteractions(mockStoreClient);
    }

    private ProductResponse createProduct(
            Long id,
            String name,
            String price,
            boolean inStock
    ) {
        ProductResponse product = new ProductResponse();
        product.setId(id);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setInStock(inStock);
        return product;
    }
}
