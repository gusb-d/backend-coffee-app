package com.example.backend.config

import io.ktor.server.config.ApplicationConfig

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
    val maxPoolSize: Int,
) {
    // Never expose the password in logs
    override fun toString(): String =
        "DatabaseConfig(url=$url, user=$user, password=****, maxPoolSize=$maxPoolSize)"

    companion object {
        private const val DEFAULT_MAX_POOL_SIZE = 10

        fun from(config: ApplicationConfig): DatabaseConfig = DatabaseConfig(
            url = config.property("database.url").getString(),
            user = config.property("database.user").getString(),
            password = config.property("database.password").getString(),
            maxPoolSize = config.propertyOrNull("database.maxPoolSize")
                ?.getString()
                ?.toIntOrNull()
                ?: DEFAULT_MAX_POOL_SIZE,
        )
    }
}
