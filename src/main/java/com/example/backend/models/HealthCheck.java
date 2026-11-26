package com.example.backend.models;

import java.time.Instant;

public record HealthCheck(HealthStatus status, HealthStatus databaseStatus, Instant checkedAt) {

    public boolean isHealthy() {
        return status == HealthStatus.UP;
    }
}
