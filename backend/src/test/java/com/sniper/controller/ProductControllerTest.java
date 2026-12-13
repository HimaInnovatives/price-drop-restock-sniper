package com.sniper.controller;

import com.sniper.entity.Product;
import com.sniper.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;


    @MockitoBean
    private ProductService productService;

    private Product createProduct() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Laptop");
        product.setStoreProductId("TEST-001");
        product.setCurrentPrice(new BigDecimal("2299.00"));
        product.setInStock(true);
        return product;
    }

    @Test
    void getAllProducts_shouldReturnProducts() throws Exception {
        when(productService.getAllProducts())
                .thenReturn(List.of(createProduct()));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Laptop"))
                .andExpect(jsonPath("$[0].currentPrice").value(2299.00));
    }

    @Test
    void getProductById_shouldReturnProduct() throws Exception {
        when(productService.getProductById(1L))
                .thenReturn(Optional.of(createProduct()));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Laptop"));
    }

    @Test
    void getProductById_shouldReturn404WhenMissing() throws Exception {
        when(productService.getProductById(9999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/products/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createProduct_shouldReturnCreatedProduct() throws Exception {
        Product product = createProduct();

        when(productService.saveProduct(any(Product.class)))
                .thenReturn(product);

        String request = """
                {
                    "name": "Test Laptop",
                    "storeProductId": "TEST-001",
                    "currentPrice": 2299.00,
                    "inStock": true
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Laptop"));
    }

    @Test
    void updateProduct_shouldReturnUpdatedProduct() throws Exception {
        Product product = createProduct();
        product.setCurrentPrice(new BigDecimal("2399.00"));

        when(productService.updateProduct(
                eq(1L),
                eq(new BigDecimal("2399.00")),
                eq(true)))
                .thenReturn(Optional.of(product));

        String request = """
                {
                    "currentPrice": 2399.00,
                    "inStock": true
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPrice").value(2399.00));
    }

    @Test
    void updateProduct_shouldReturn404WhenMissing() throws Exception {
        when(productService.updateProduct(
                eq(9999L),
                eq(new BigDecimal("1000.00")),
                eq(true)))
                .thenReturn(Optional.empty());

        String request = """
                {
                    "currentPrice": 1000.00,
                    "inStock": true
                }
                """;

        mockMvc.perform(put("/api/products/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateProductByStoreId_shouldReturnUpdatedProduct() throws Exception {
        Product product = createProduct();

        when(productService.updateProductByStoreProductId(
                eq("TEST-001"),
                eq(new BigDecimal("2399.00")),
                eq(false)))
                .thenReturn(Optional.of(product));

        String request = """
                {
                    "currentPrice": 2399.00,
                    "inStock": false
                }
                """;

        mockMvc.perform(put("/api/products/store/TEST-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());
    }
}
