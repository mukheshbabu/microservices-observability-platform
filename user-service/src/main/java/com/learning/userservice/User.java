package com.learning.userservice;

/**
 * A tiny data holder for a user.
 *
 * `record` is a Java 17 feature: it auto-generates the constructor, getters,
 * equals/hashCode, and toString for these fields. Spring will automatically
 * turn this into JSON like: {"id":1,"name":"Alice","email":"alice@example.com"}
 */
public record User(Long id, String name, String email) {
}
