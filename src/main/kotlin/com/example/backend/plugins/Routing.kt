package com.example.backend.plugins

import com.example.backend.controllers.AuthController
import com.example.backend.controllers.HealthController
import com.example.backend.controllers.HelloController
import io.ktor.server.application.Application
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.koin.ktor.ext.inject

const val API_V1_PREFIX = "/api/v1"

fun Application.configureRouting() {
    val helloController by inject<HelloController>()
    val healthController by inject<HealthController>()
    val authController by inject<AuthController>()

    routing {
        route(API_V1_PREFIX) {
            helloController.registerRoutes(this)
            healthController.registerRoutes(this)
            authController.registerRoutes(this)
        }
    }
}
