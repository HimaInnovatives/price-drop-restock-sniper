package com.sniper.controller;

import com.sniper.entity.Product;
import com.sniper.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.sniper.dto.ProductRequest;
import java.util.List;
import com.sniper.dto.ProductUpdateRequest;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody ProductRequest request) {

        Product product = new Product();
        product.setName(request.getName());
        product.setStoreProductId(request.getStoreProductId());
        product.setCurrentPrice(request.getCurrentPrice());
        product.setInStock(request.getInStock());

        Product savedProduct = productService.saveProduct(product);

        return ResponseEntity.ok(savedProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {

        return productService.updateProduct(
                        id,
                        request.getCurrentPrice(),
                        request.getInStock()
                ).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/store/{storeProductId}")
    public ResponseEntity<Product> updateProductByStoreProductId(
            @PathVariable String storeProductId,
            @Valid @RequestBody ProductUpdateRequest request) {

        return productService.updateProductByStoreProductId(
                        storeProductId,
                        request.getCurrentPrice(),
                        request.getInStock()
                ).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}