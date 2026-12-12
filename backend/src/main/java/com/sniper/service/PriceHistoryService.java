package com.sniper.service;

import com.sniper.entity.PriceHistory;
import com.sniper.repository.PriceHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceHistoryService {

    private final PriceHistoryRepository priceHistoryRepository;

    public PriceHistoryService(PriceHistoryRepository priceHistoryRepository) {
        this.priceHistoryRepository = priceHistoryRepository;
    }

    public List<PriceHistory> getPriceHistoryByProductId(Long productId) {
        return priceHistoryRepository
                .findByProductIdOrderByCheckedAtDesc(productId);
    }

    public PriceHistory savePriceHistory(PriceHistory priceHistory) {
        return priceHistoryRepository.save(priceHistory);
    }
}