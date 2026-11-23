package com.example.backend.services

import com.example.backend.models.HealthCheck

interface HealthService {
    suspend fun checkHealth(): HealthCheck
}
