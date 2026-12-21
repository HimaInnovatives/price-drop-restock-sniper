
package com.sniper.price_poller.client;

import com.sniper.price_poller.config.HttpRetryExecutor;
import com.sniper.price_poller.dto.ProductResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class MockStoreClientTest {

    private MockStoreClient mockStoreClient;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder();

        server = MockRestServiceServer.bindTo(builder).build();

        HttpRetryExecutor retryExecutor =
                new HttpRetryExecutor(3, Duration.ZERO);

        mockStoreClient = new MockStoreClient(
                builder,
                retryExecutor,
                "http://localhost:8081"
        );
    }

    @Test
    void shouldFetchProductSuccessfully() {

        server.expect(requestTo(
                        "http://localhost:8081/store/products/1"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        {
                            "id": 1,
                            "name": "Laptop",
                            "price": 55000.00,
                            "inStock": true
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        ProductResponse product =
                mockStoreClient.getProduct(1L);

        assertNotNull(product);
        assertEquals(1L, product.getId());
        assertEquals("Laptop", product.getName());
        assertEquals(new BigDecimal("55000.00"), product.getPrice());
        assertTrue(product.isInStock());

        server.verify();
    }

    @Test
    void shouldRetryProductRequestAfterServerError() {

        server.expect(requestTo(
                        "http://localhost:8081/store/products/1"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        server.expect(requestTo(
                        "http://localhost:8081/store/products/1"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        {
                            "id": 1,
                            "name": "Laptop",
                            "price": 55000.00,
                            "inStock": true
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        ProductResponse product =
                mockStoreClient.getProduct(1L);

        assertEquals("Laptop", product.getName());
        assertEquals(new BigDecimal("55000.00"), product.getPrice());

        server.verify();
    }

    @Test
    void shouldFailAfterThreeServerErrors() {

        for (int attempt = 0; attempt < 3; attempt++) {

            server.expect(requestTo(
                            "http://localhost:8081/store/products/1"
                    ))
                    .andExpect(method(HttpMethod.GET))
                    .andRespond(withServerError());
        }

        assertThrows(
                IllegalStateException.class,
                () -> mockStoreClient.getProduct(1L)
        );

        server.verify();
    }

    @Test
    void shouldNotRetryWhenProductIsNotFound() {

        server.expect(requestTo(
                        "http://localhost:8081/store/products/99"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(
                IllegalStateException.class,
                () -> mockStoreClient.getProduct(99L)
        );

        server.verify();
    }
}
