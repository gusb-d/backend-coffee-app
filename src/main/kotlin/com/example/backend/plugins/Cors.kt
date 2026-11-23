package com.example.backend.plugins

import com.example.backend.config.CorsConfig
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.cors.routing.CORS
import java.net.URI

fun Application.configureCors(corsConfig: CorsConfig) {
    install(CORS) {
        corsConfig.allowedOrigins.forEach { origin ->
            val uri = URI(origin)
            val hostWithPort = if (uri.port != -1) "${uri.host}:${uri.port}" else uri.host
            allowHost(hostWithPort, schemes = listOf(uri.scheme))
        }
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Patch)
        allowMethod(HttpMethod.Delete)
    }
}
