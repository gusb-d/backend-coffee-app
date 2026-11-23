package com.example.backend.config

import io.ktor.server.config.ApplicationConfig

/** Aggregates every typed configuration section read from application.yaml. */
data class AppConfig(
    val database: DatabaseConfig,
    val jwt: JwtConfig,
    val googleAuth: GoogleAuthConfig,
    val cors: CorsConfig,
) {
    companion object {
        fun from(config: ApplicationConfig): AppConfig = AppConfig(
            database = DatabaseConfig.from(config),
            jwt = JwtConfig.from(config),
            googleAuth = GoogleAuthConfig.from(config),
            cors = CorsConfig.from(config),
        )
    }
}
