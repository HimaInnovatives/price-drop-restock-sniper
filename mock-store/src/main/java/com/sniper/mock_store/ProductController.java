
package com.sniper.mock_store;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/store/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get product details
    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {

        Product product = productService.getProduct(id);

        if (product == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Product not found with id: " + id
            );
        }

        return product;
    }


    // Update product price

    @PostMapping("/{id}/price")
    public Product updatePrice(
            @PathVariable Long id,
            @RequestParam double price) {

        Product product = productService.getProduct(id);

        if (product == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Product not found with id: " + id
            );
        }

        if (price <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Price must be greater than zero"
            );
        }

        return productService.updatePrice(id, price);
    }


    // Update product stock status

    @PostMapping("/{id}/stock")
    public Product updateStock(
            @PathVariable Long id,
            @RequestParam boolean inStock) {

        Product product = productService.getProduct(id);

        if (product == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Product not found with id: " + id
            );
        }

        return productService.updateStock(id, inStock);
    }
}
