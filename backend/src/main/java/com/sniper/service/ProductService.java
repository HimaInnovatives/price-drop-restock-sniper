
package com.sniper.service;

import com.sniper.entity.Product;
import com.sniper.entity.PriceHistory;
import com.sniper.exception.DuplicateProductException;
import com.sniper.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final PriceHistoryService priceHistoryService;

    public ProductService(
            ProductRepository productRepository,
            PriceHistoryService priceHistoryService) {
        this.productRepository = productRepository;
        this.priceHistoryService = priceHistoryService;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Optional<Product> getProductByStoreProductId(String storeProductId) {
        return productRepository.findByStoreProductId(storeProductId);
    }

    @Transactional
    public Product saveProduct(Product product) {

        if (product.getStoreProductId() != null
                && productRepository.findByStoreProductId(
                product.getStoreProductId()).isPresent()) {

            throw new DuplicateProductException(
                    "A product with this store product ID already exists."
            );
        }

        LocalDateTime checkedAt = LocalDateTime.now();
        product.setLastCheckedAt(checkedAt);

        Product savedProduct = productRepository.save(product);

        // Save the initial price and stock status in price history.
        PriceHistory history = new PriceHistory();
        history.setProduct(savedProduct);
        history.setPrice(savedProduct.getCurrentPrice());
        history.setInStock(savedProduct.getInStock());
        history.setCheckedAt(checkedAt);

        priceHistoryService.savePriceHistory(history);

        return savedProduct;
    }

    @Transactional
    public Optional<Product> updateProduct(
            Long id,
            BigDecimal currentPrice,
            Boolean inStock) {

        Optional<Product> optionalProduct =
                productRepository.findById(id);

        if (optionalProduct.isEmpty()) {
            return Optional.empty();
        }

        Product product = optionalProduct.get();

        boolean priceChanged =
                product.getCurrentPrice().compareTo(currentPrice) != 0;

        boolean stockChanged =
                !product.getInStock().equals(inStock);

        LocalDateTime checkedAt = LocalDateTime.now();

        product.setCurrentPrice(currentPrice);
        product.setInStock(inStock);
        product.setLastCheckedAt(checkedAt);

        Product updatedProduct = productRepository.save(product);

        if (priceChanged || stockChanged) {

            PriceHistory history = new PriceHistory();
            history.setProduct(updatedProduct);
            history.setPrice(currentPrice);
            history.setInStock(inStock);
            history.setCheckedAt(checkedAt);

            priceHistoryService.savePriceHistory(history);
        }

        return Optional.of(updatedProduct);
    }

    @Transactional
    public Optional<Product> updateProductByStoreProductId(
            String storeProductId,
            BigDecimal currentPrice,
            Boolean inStock) {

        Optional<Product> product =
                productRepository.findByStoreProductId(storeProductId);

        if (product.isEmpty()) {
            return Optional.empty();
        }

        return updateProduct(
                product.get().getId(),
                currentPrice,
                inStock
        );
    }
}
