package com.donguri.apiserver.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Random;

@RestController
@RequestMapping("/api")
public class HelloController {

    private static final Logger logger = LoggerFactory.getLogger(HelloController.class);
    private final Counter helloCounter;
    private final Counter slowCounter;
    private final Counter errorCounter;
    private final Random random = new Random();

    public HelloController(MeterRegistry meterRegistry) {
        this.helloCounter = Counter.builder("api.hello.requests")
                .description("Total number of hello requests")
                .tag("endpoint", "/api/hello")
                .register(meterRegistry);

        this.slowCounter = Counter.builder("api.slow.requests")
                .description("Total number of slow requests")
                .tag("endpoint", "/api/slow")
                .register(meterRegistry);

        this.errorCounter = Counter.builder("api.error.requests")
                .description("Total number of error requests")
                .tag("endpoint", "/api/error")
                .register(meterRegistry);
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "World") String name) {
        logger.info("Received hello request for name: {}", name);
        helloCounter.increment();

        String response = "Hello, " + name + "!";
        logger.debug("Returning response: {}", response);

        return response;
    }

    @GetMapping("/slow")
    public String slow() throws InterruptedException {
        logger.info("Received slow request");
        slowCounter.increment();

        long delay = 500 + random.nextInt(1000);
        logger.debug("Simulating slow response with delay: {} ms", delay);

        Thread.sleep(delay);

        logger.info("Slow request completed");
        return "Slow response completed after " + delay + "ms";
    }

    @GetMapping("/error")
    public String error() {
        logger.warn("Received error request - simulating error");
        errorCounter.increment();

        if (random.nextBoolean()) {
            logger.error("Simulated error occurred!");
            throw new RuntimeException("Simulated error for testing!");
        }

        return "Error endpoint - no error this time";
    }

    @GetMapping("/health")
    public String health() {
        logger.debug("Health check requested");
        return "OK";
    }
}

