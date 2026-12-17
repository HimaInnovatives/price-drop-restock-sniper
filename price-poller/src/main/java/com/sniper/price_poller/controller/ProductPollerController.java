package com.sniper.price_poller.controller;

import com.sniper.price_poller.service.PricePollingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/poller/products")
public class ProductPollerController {

    private final PricePollingService pricePollingService;

    public ProductPollerController(
            PricePollingService pricePollingService) {
        this.pricePollingService = pricePollingService;
    }

    @PostMapping("/poll")
    public ResponseEntity<String> pollActiveProducts() {

        pricePollingService.pollActiveProducts();

        return ResponseEntity.ok(
                "Active product polling completed."
        );
    }
}
