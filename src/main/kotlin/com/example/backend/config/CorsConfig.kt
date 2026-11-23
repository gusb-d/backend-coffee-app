package com.example.backend.config

import io.ktor.server.config.ApplicationConfig

data class CorsConfig(val allowedOrigins: List<String>) {
    companion object {
        fun from(config: ApplicationConfig): CorsConfig = CorsConfig(
            allowedOrigins = config.propertyOrNull("cors.allowedOrigins")
                ?.getString()
                .orEmpty()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() },
        )
    }
}
