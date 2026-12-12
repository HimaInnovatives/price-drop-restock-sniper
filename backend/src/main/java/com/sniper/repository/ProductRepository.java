package com.sniper.repository;

import com.sniper.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByStoreProductId(String storeProductId);
}
