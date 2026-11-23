package com.example.backend.plugins

import com.example.backend.config.DatabaseConfig
import com.example.backend.config.JwtConfig
import com.example.backend.config.appModule
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureDependencyInjection(databaseConfig: DatabaseConfig, jwtConfig: JwtConfig) {
    install(Koin) {
        slf4jLogger()
        modules(appModule(databaseConfig, jwtConfig))
    }
}
