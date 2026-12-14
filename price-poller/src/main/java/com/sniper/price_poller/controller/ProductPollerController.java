package com.sniper.price_poller.controller;

import com.sniper.price_poller.dto.ProductResponse;
import com.sniper.price_poller.service.PricePollingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/poller/products")
public class ProductPollerController {

    private final PricePollingService pricePollingService;

    public ProductPollerController(PricePollingService pricePollingService) {
        this.pricePollingService = pricePollingService;
    }

    @GetMapping("/{id}")
    public ProductResponse pollProduct(@PathVariable Long id) {
        return pricePollingService.pollProduct(id);
    }
}
