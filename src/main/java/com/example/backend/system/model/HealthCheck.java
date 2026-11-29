package com.example.backend.system.model;

import java.time.Instant;

public record HealthCheck(HealthStatus status, HealthStatus databaseStatus, Instant checkedAt) {

    public boolean isHealthy() {
        return status == HealthStatus.UP;
    }
}
