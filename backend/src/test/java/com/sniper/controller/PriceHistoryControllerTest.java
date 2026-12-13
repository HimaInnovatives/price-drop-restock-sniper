package com.sniper.controller;

import com.sniper.entity.PriceHistory;
import com.sniper.entity.Product;
import com.sniper.service.PriceHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PriceHistoryController.class)
class PriceHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PriceHistoryService priceHistoryService;

    @Test
    void shouldReturnPriceHistoryForProduct() throws Exception {

        Product product = new Product();
        product.setId(2L);

        PriceHistory history = new PriceHistory();
        history.setId(101L);
        history.setProduct(product);
        history.setPrice(new BigDecimal("2299.00"));
        history.setInStock(true);
        history.setCheckedAt(LocalDateTime.of(2026, 12, 13, 10, 30));

        when(priceHistoryService.getPriceHistoryByProductId(2L))
                .thenReturn(List.of(history));

        mockMvc.perform(get("/api/products/2/price-history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101))
                .andExpect(jsonPath("$[0].productId").value(2))
                .andExpect(jsonPath("$[0].price").value(2299.00))
                .andExpect(jsonPath("$[0].inStock").value(true))
                .andExpect(jsonPath("$[0].checkedAt")
                        .value("2026-12-13T10:30:00"));
    }

    @Test
    void shouldReturnEmptyListWhenNoPriceHistoryExists() throws Exception {

        when(priceHistoryService.getPriceHistoryByProductId(2L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/products/2/price-history"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
