package com.learning.notificationservice;

/**
 * The JSON body a caller POSTs to /notify, e.g.:
 *   { "to": "alice@example.com", "message": "Your order #5 is confirmed" }
 *
 * Spring automatically converts the incoming JSON into this record
 * (this is the reverse of what we saw with GET responses).
 */
public record NotificationRequest(String to, String message) {
}
