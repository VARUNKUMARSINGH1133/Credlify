package com.Credlify.demo.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {

    @Autowired
    private HealthEndpoint healthEndpoint;

    @GetMapping("/health")
    public HealthComponent health() {
        return healthEndpoint.health();
    }
}