
package com.sniper.mock_store;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProductService {

    private final Map<Long, Product> products = new HashMap<>();

    public ProductService() {
        products.put(1L, new Product(1L, "Laptop", 55000.00, true));
        products.put(2L, new Product(2L, "Mobile", 25000.00, true));
        products.put(3L, new Product(3L, "Headphones", 2000.00, false));
        products.put(4L, new Product(4L, "Keyboard", 1500.00, true));
    }

    public Product getProduct(Long id) {
        return products.get(id);
    }

    public Product updatePrice(Long id, double price) {
        Product product = products.get(id);

        if (product != null) {
            product.setPrice(price);
        }

        return product;
    }

    public Product updateStock(Long id, boolean inStock) {
        Product product = products.get(id);

        if (product != null) {
            product.setInStock(inStock);
        }

        return product;
    }
}
