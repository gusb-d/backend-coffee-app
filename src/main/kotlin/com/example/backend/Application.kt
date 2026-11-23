package com.example.backend

import com.example.backend.config.DatabaseConfig
import com.example.backend.plugins.configureDatabase
import com.example.backend.plugins.configureDependencyInjection
import com.example.backend.plugins.configureMonitoring
import com.example.backend.plugins.configureRouting
import com.example.backend.plugins.configureSerialization
import com.example.backend.plugins.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val databaseConfig = DatabaseConfig.from(environment.config)

    configureDependencyInjection(databaseConfig)
    configureMonitoring()
    configureSerialization()
    configureStatusPages()
    configureDatabase()
    configureRouting()
}
