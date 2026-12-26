package com.learning.orderservice.dto;

/**
 * A local copy of the shape returned by user-service's GET /users/{id}.
 *
 * Each service owns its own classes. order-service doesn't share code with
 * user-service; it just needs a matching shape to read the JSON response into.
 */
public record UserDto(Long id, String name, String email) {
}
