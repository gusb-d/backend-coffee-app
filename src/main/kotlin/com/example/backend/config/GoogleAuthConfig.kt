package com.example.backend.config

import io.ktor.server.config.ApplicationConfig

data class GoogleAuthConfig(
    val clientId: String,
    val allowedDomains: Set<String>,
) {
    val isEnabled: Boolean get() = clientId.isNotBlank()

    companion object {
        fun from(config: ApplicationConfig): GoogleAuthConfig = GoogleAuthConfig(
            clientId = config.propertyOrNull("auth.google.clientId")?.getString()?.trim().orEmpty(),
            allowedDomains = config.propertyOrNull("auth.google.allowedDomains")
                ?.getString()
                .orEmpty()
                .split(",")
                .map { it.trim().lowercase() }
                .filter { it.isNotEmpty() }
                .toSet(),
        )
    }
}
