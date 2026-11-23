package com.example.backend.plugins

import com.example.backend.config.JwtConfig
import com.example.backend.dtos.ErrorResponseDto
import com.example.backend.security.JwtClaims
import com.example.backend.security.TokenType
import com.example.backend.services.TokenService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.response.respond
import org.koin.ktor.ext.inject

const val JWT_AUTH = "auth-jwt"

fun Application.configureSecurity() {
    val jwtConfig by inject<JwtConfig>()
    val tokenService by inject<TokenService>()

    install(Authentication) {
        jwt(JWT_AUTH) {
            realm = jwtConfig.realm
            verifier(tokenService.accessTokenVerifier())
            validate { credential ->
                val tokenType = credential.payload.getClaim(JwtClaims.TOKEN_TYPE).asString()
                val hasSubject = !credential.payload.subject.isNullOrBlank()
                if (tokenType == TokenType.ACCESS.value && hasSubject) JWTPrincipal(credential.payload) else null
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponseDto(
                        status = HttpStatusCode.Unauthorized.value,
                        error = HttpStatusCode.Unauthorized.description,
                        message = "Access token is missing, invalid or expired",
                    )
                )
            }
        }
    }
}
