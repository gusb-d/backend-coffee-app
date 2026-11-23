package com.example.backend.plugins

import com.example.backend.config.DatabaseFactory
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import org.koin.ktor.ext.inject

fun Application.configureDatabase() {
    val databaseFactory by inject<DatabaseFactory>()

    databaseFactory.connect()

    monitor.subscribe(ApplicationStopped) {
        databaseFactory.close()
    }
}
