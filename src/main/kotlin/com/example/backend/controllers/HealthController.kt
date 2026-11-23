package com.example.backend.controllers

import com.example.backend.mappers.toResponseDto
import com.example.backend.services.HealthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

class HealthController(private val healthService: HealthService) {

    fun registerRoutes(route: Route) {
        route.get("/health") {
            val healthCheck = healthService.checkHealth()
            val status = if (healthCheck.isHealthy) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable
            call.respond(status, healthCheck.toResponseDto())
        }
    }
}
