package com.learning.productservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API for products. Leaf service: calls no one.
 * In-memory catalog (no database yet).
 */
@RestController
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final Map<Long, Product> products = new LinkedHashMap<>();

    public ProductController() {
        products.put(1L, new Product(1L, "Laptop", 999.99));
        products.put(2L, new Product(2L, "Wireless Mouse", 24.99));
        products.put(3L, new Product(3L, "Mechanical Keyboard", 79.50));
        products.put(4L, new Product(4L, "Monitor", 199.00));
    }

    /** GET /products -> the whole catalog. */
    @GetMapping("/products")
    public Collection<Product> getAllProducts() {
        log.info("Listing all products (count={})", products.size());
        return products.values();
    }

    /**
     * GET /products/{id} -> one product, or 404 if unknown.
     * order-service calls this to get the price when building an order.
     */
    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        Product product = products.get(id);
        if (product == null) {
            log.warn("Product not found: id={}", id);
            return ResponseEntity.notFound().build();
        }
        log.info("Returning product id={} name={} price={}", id, product.name(), product.price());
        return ResponseEntity.ok(product);
    }
}
