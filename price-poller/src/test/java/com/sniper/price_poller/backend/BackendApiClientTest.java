package com.sniper.price_poller.backend;

import com.sniper.price_poller.dto.BackendProductResponse;
import com.sniper.price_poller.dto.ProductRegistrationRequest;
import com.sniper.price_poller.dto.ProductUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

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

        backendApiClient = new BackendApiClient(
                builder,
                "http://localhost:8080"
        );
    }

    @Test
    void shouldRegisterProductSuccessfully() {
        String responseJson = """
                {
                    "id": 1,
                    "name": "Laptop",
                    "storeProductId": "MOCK-STORE-1",
                    "currentPrice": 50000.0,
                    "inStock": true,
                    "lastCheckedAt": "2026-12-12T14:30:00"
                }
                """;

        server.expect(requestTo("http://localhost:8080/api/products"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                            "name": "Laptop",
                            "storeProductId": "MOCK-STORE-1",
                            "currentPrice": 50000.0,
                            "inStock": true
                        }
                        """))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        ProductRegistrationRequest request =
                new ProductRegistrationRequest(
                        "Laptop",
                        "MOCK-STORE-1",
                        50000.0,
                        true
                );

        BackendProductResponse response =
                backendApiClient.registerProduct(request);

        assertEquals(1L, response.id());
        assertEquals("MOCK-STORE-1", response.storeProductId());
        assertEquals(50000.0, response.currentPrice());

        server.verify();
    }

    @Test
    void shouldFindExistingProductWhenRegistrationReturnsConflict() {
        String responseJson = """
                [
                    {
                        "id": 1,
                        "name": "Laptop",
                        "storeProductId": "MOCK-STORE-1",
                        "currentPrice": 50000.0,
                        "inStock": true,
                        "lastCheckedAt": "2026-12-12T14:30:00"
                    }
                ]
                """;

        server.expect(requestTo("http://localhost:8080/api/products"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        server.expect(requestTo("http://localhost:8080/api/products"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        ProductRegistrationRequest request =
                new ProductRegistrationRequest(
                        "Laptop",
                        "MOCK-STORE-1",
                        50000.0,
                        true
                );

        BackendProductResponse response =
                backendApiClient.registerProduct(request);

        assertEquals(1L, response.id());
        assertEquals("MOCK-STORE-1", response.storeProductId());

        server.verify();
    }

    @Test
    void shouldThrowExceptionWhenConflictProductCannotBeFound() {
        server.expect(requestTo("http://localhost:8080/api/products"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        server.expect(requestTo("http://localhost:8080/api/products"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[]",
                        MediaType.APPLICATION_JSON
                ));

        ProductRegistrationRequest request =
                new ProductRegistrationRequest(
                        "Laptop",
                        "MOCK-STORE-99",
                        50000.0,
                        true
                );

        assertThrows(
                IllegalStateException.class,
                () -> backendApiClient.registerProduct(request)
        );

        server.verify();
    }

    @Test
    void shouldUpdateProductSuccessfully() {
        server.expect(requestTo(
                        "http://localhost:8080/api/products/store/MOCK-STORE-1"
                ))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                            "currentPrice": 48000.0,
                            "inStock": true
                        }
                        """))
                .andRespond(withSuccess());

        ProductUpdateRequest request =
                new ProductUpdateRequest(48000.0, true);

        assertDoesNotThrow(() ->
                backendApiClient.updateProduct(
                        "MOCK-STORE-1",
                        request
                )
        );

        server.verify();
    }

    @Test
    void shouldThrowExceptionWhenBackendUpdateFails() {
        server.expect(requestTo(
                        "http://localhost:8080/api/products/store/MOCK-STORE-1"
                ))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withServerError());

        ProductUpdateRequest request =
                new ProductUpdateRequest(48000.0, true);

        assertThrows(
                IllegalStateException.class,
                () -> backendApiClient.updateProduct(
                        "MOCK-STORE-1",
                        request
                )
        );

        server.verify();
    }
}