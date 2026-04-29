package com.traffic.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple controller to verify that the application is running.
 */
@RestController
public class TestController {

    /**
     * Endpoint to check health.
     * Accessible at: http://localhost:8080/api/health
     */
    @GetMapping("/api/health")
    public String checkHealth() {
        return "Smart City Traffic Intelligence Platform is RUNNING successfully!";
    }
}
