package com.learning.notificationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST API for notifications. Leaf service: calls no one.
 *
 * In a real system this would send an email/SMS/push. Here we just LOG it,
 * which is perfect for learning: we'll see these logs flow into Kibana (ELK).
 */
@RestController
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    /**
     * POST /notify  with a JSON body {"to":..., "message":...}
     *
     * @PostMapping   -> handles HTTP POST (used when the caller SENDS us data)
     * @RequestBody   -> convert the incoming JSON into a NotificationRequest object
     */
    @PostMapping("/notify")
    public Map<String, String> notify(@RequestBody NotificationRequest request) {
        log.info("NOTIFY -> to='{}' message='{}'", request.to(), request.message());
        return Map.of(
            "status", "sent",
            "to", request.to()
        );
    }
}
