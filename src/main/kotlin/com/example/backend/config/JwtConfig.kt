package com.example.backend.config

import io.ktor.server.config.ApplicationConfig

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val accessTokenExpirationMinutes: Long,
    val refreshTokenExpirationDays: Long,
) {
    init {
        require(secret.length >= MIN_SECRET_LENGTH) {
            "JWT secret must be at least $MIN_SECRET_LENGTH characters long"
        }
    }

    // Never expose the secret in logs
    override fun toString(): String =
        "JwtConfig(issuer=$issuer, audience=$audience, realm=$realm, secret=****, " +
            "accessTokenExpirationMinutes=$accessTokenExpirationMinutes, " +
            "refreshTokenExpirationDays=$refreshTokenExpirationDays)"

    companion object {
        private const val MIN_SECRET_LENGTH = 32

        fun from(config: ApplicationConfig): JwtConfig = JwtConfig(
            secret = config.property("jwt.secret").getString(),
            issuer = config.property("jwt.issuer").getString(),
            audience = config.property("jwt.audience").getString(),
            realm = config.property("jwt.realm").getString(),
            accessTokenExpirationMinutes = config.property("jwt.accessTokenExpirationMinutes").getString().toLong(),
            refreshTokenExpirationDays = config.property("jwt.refreshTokenExpirationDays").getString().toLong(),
        )
    }
}
