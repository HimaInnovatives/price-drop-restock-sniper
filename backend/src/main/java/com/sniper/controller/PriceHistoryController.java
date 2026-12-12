package com.sniper.controller;

import com.sniper.dto.PriceHistoryResponse;
import com.sniper.entity.PriceHistory;
import com.sniper.service.PriceHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/price-history")
public class PriceHistoryController {

    private final PriceHistoryService priceHistoryService;

    public PriceHistoryController(
            PriceHistoryService priceHistoryService) {
        this.priceHistoryService = priceHistoryService;
    }

    @GetMapping
    public List<PriceHistoryResponse> getPriceHistory(
            @PathVariable Long productId) {

        List<PriceHistory> history =
                priceHistoryService.getPriceHistoryByProductId(productId);

        return history.stream()
                .map(record -> new PriceHistoryResponse(
                        record.getId(),
                        record.getProduct().getId(),
                        record.getPrice(),
                        record.getInStock(),
                        record.getCheckedAt()
                ))
                .toList();
    }
}