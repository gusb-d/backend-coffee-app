package com.example.backend.models

import java.time.Instant

enum class HealthStatus { UP, DOWN }

data class HealthCheck(
    val status: HealthStatus,
    val databaseStatus: HealthStatus,
    val checkedAt: Instant,
) {
    val isHealthy: Boolean get() = status == HealthStatus.UP
}
