package com.learning.productservice;

/**
 * A product in our catalog.
 * `price` is a double for simplicity (real systems use BigDecimal for money).
 * Spring serializes this to JSON like: {"id":1,"name":"Laptop","price":999.99}
 */
public record Product(Long id, String name, double price) {
}
