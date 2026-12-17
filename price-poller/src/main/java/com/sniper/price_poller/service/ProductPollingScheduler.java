package com.sniper.price_poller.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProductPollingScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(ProductPollingScheduler.class);

    private final PricePollingService pricePollingService;

    public ProductPollingScheduler(
            PricePollingService pricePollingService) {
        this.pricePollingService = pricePollingService;
    }

    @Scheduled(fixedRate = 30000)
    public void pollProductsAutomatically() {

        logger.info("Automatic polling cycle started...");

        try {
            pricePollingService.pollActiveProducts();

        } catch (Exception e) {

            logger.error(
                    "Automatic polling cycle failed: {}",
                    e.getMessage(),
                    e
            );
        }

        logger.info("Automatic polling cycle completed.");
    }
}
