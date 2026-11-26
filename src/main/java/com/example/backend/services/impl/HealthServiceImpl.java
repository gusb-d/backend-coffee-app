package com.example.backend.services.impl;

import com.example.backend.models.HealthCheck;
import com.example.backend.models.HealthStatus;
import com.example.backend.services.HealthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public HealthCheck checkHealth() {
        HealthStatus databaseStatus = checkDatabase();
        return new HealthCheck(databaseStatus, databaseStatus, Instant.now());
    }

    private HealthStatus checkDatabase() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return Integer.valueOf(1).equals(result) ? HealthStatus.UP : HealthStatus.DOWN;
        } catch (Exception exception) {
            log.warn("Database health check failed: {}", exception.getMessage());
            return HealthStatus.DOWN;
        }
    }
}
