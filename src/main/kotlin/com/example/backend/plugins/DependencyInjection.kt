package com.example.backend.plugins

import com.example.backend.config.AppConfig
import com.example.backend.config.appModule
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureDependencyInjection(appConfig: AppConfig) {
    install(Koin) {
        slf4jLogger()
        modules(appModule(appConfig))
    }
}
