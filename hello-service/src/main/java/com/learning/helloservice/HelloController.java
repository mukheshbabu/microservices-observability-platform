package com.learning.helloservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HelloController {

    // A "logger" lets us write log messages. These go to the console AND to Logstash/ELK.
    private static final Logger log = LoggerFactory.getLogger(HelloController.class);

    // Endpoint #1: GET http://localhost:8080/hello
    // Returns a simple text greeting.
    @GetMapping("/hello")
    public String sayHello() {
        log.info("Handling request for /hello");
        return "Hello from my first microservice!";
    }

    // Endpoint #2: GET http://localhost:8080/greet?name=Alice
    // Takes a "name" from the URL and returns JSON.
    @GetMapping("/greet")
    public Map<String, String> greet(@RequestParam(defaultValue = "friend") String name) {
        log.info("Handling request for /greet with name={}", name);
        return Map.of(
            "message", "Hello, " + name + "!",
            "service", "hello-service"
        );
    }

    // Endpoint #3: GET http://localhost:8080/bye
    // My own endpoint that returns a goodbye message.
    @GetMapping("/bye")
    public String sayBye() {
        log.info("Handling request for /bye");
        return "Goodbye from my first microservice!";
    }
}
