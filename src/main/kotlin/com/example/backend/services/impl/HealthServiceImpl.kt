package com.example.backend.services.impl

import com.example.backend.config.DatabaseFactory
import com.example.backend.models.HealthCheck
import com.example.backend.models.HealthStatus
import com.example.backend.services.HealthService
import org.slf4j.LoggerFactory
import java.time.Instant

class HealthServiceImpl(private val databaseFactory: DatabaseFactory) : HealthService {

    private val logger = LoggerFactory.getLogger(HealthServiceImpl::class.java)

    override suspend fun checkHealth(): HealthCheck {
        val databaseStatus = try {
            if (databaseFactory.isHealthy()) HealthStatus.UP else HealthStatus.DOWN
        } catch (exception: Exception) {
            logger.warn("Database health check failed: {}", exception.message)
            HealthStatus.DOWN
        }

        return HealthCheck(
            status = databaseStatus,
            databaseStatus = databaseStatus,
            checkedAt = Instant.now(),
        )
    }
}
