package com.drogaria.erp.controller;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        boolean databaseUp;
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            databaseUp = result != null && result == 1;
        } catch (Exception e) {
            databaseUp = false;
        }
        return Map.of(
                "status", databaseUp ? "ok" : "degraded",
                "database", databaseUp ? "connected" : "unavailable",
                "timestamp", OffsetDateTime.now().toString()
        );
    }
}
