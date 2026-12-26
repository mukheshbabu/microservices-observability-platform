package com.learning.userservice;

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
 * REST API for users.
 *
 * This is a LEAF service: it does not call any other service.
 * Data lives in a simple in-memory Map (no database yet) so we can focus on
 * how services connect, not on SQL.
 */
@RestController
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    // Our "database": a Map of id -> User, pre-filled with a few sample users.
    private final Map<Long, User> users = new LinkedHashMap<>();

    public UserController() {
        users.put(1L, new User(1L, "Alice", "alice@example.com"));
        users.put(2L, new User(2L, "Bob", "bob@example.com"));
        users.put(3L, new User(3L, "Charlie", "charlie@example.com"));
    }

    /** GET /users -> the full list of users. */
    @GetMapping("/users")
    public Collection<User> getAllUsers() {
        log.info("Listing all users (count={})", users.size());
        return users.values();
    }

    /**
     * GET /users/{id} -> one user, or HTTP 404 if that id doesn't exist.
     *
     * The 404 is important: order-service will call this to VERIFY a user exists.
     * A missing user must clearly say "not found" so the caller can react.
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        User user = users.get(id);
        if (user == null) {
            log.warn("User not found: id={}", id);
            return ResponseEntity.notFound().build();   // HTTP 404
        }
        log.info("Returning user id={} name={}", id, user.name());
        return ResponseEntity.ok(user);                 // HTTP 200 + JSON body
    }
}
