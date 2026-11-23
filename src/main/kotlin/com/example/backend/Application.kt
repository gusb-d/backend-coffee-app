package com.example.backend

import com.example.backend.config.AppConfig
import com.example.backend.plugins.configureCors
import com.example.backend.plugins.configureDatabase
import com.example.backend.plugins.configureDependencyInjection
import com.example.backend.plugins.configureMonitoring
import com.example.backend.plugins.configureRouting
import com.example.backend.plugins.configureSecurity
import com.example.backend.plugins.configureSerialization
import com.example.backend.plugins.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val appConfig = AppConfig.from(environment.config)

    configureDependencyInjection(appConfig)
    configureMonitoring()
    configureCors(appConfig.cors)
    configureSerialization()
    configureStatusPages()
    configureDatabase()
    configureSecurity()
    configureRouting()
}
