package com.learning.orderservice.dto;

/**
 * A local copy of the shape returned by product-service's GET /products/{id}.
 */
public record ProductDto(Long id, String name, double price) {
}
