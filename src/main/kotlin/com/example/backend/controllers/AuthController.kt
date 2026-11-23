package com.example.backend.controllers

import com.example.backend.dtos.ProviderLoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.exceptions.ValidationException
import com.example.backend.mappers.toResponseDto
import com.example.backend.plugins.JWT_AUTH
import com.example.backend.services.AuthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

class AuthController(private val authService: AuthService) {

    fun registerRoutes(route: Route) {
        route.route("/auth") {
            // Lists enabled providers so the frontend knows which sign-in buttons to show
            get("/providers") {
                val providers = authService.getAvailableProviders().map { it.toResponseDto() }
                call.respond(HttpStatusCode.OK, providers)
            }

            // POST /auth/login/google  { "idToken": "..." }
            post("/login/{provider}") {
                val providerId = call.parameters["provider"]
                    ?: throw ValidationException("Authentication provider is required")
                val request = call.receive<ProviderLoginRequestDto>()
                val session = authService.loginWithProvider(providerId, request)
                call.respond(HttpStatusCode.OK, session.toResponseDto())
            }

            post("/refresh") {
                val request = call.receive<RefreshTokenRequestDto>()
                val session = authService.refresh(request)
                call.respond(HttpStatusCode.OK, session.toResponseDto())
            }

            authenticate(JWT_AUTH) {
                get("/me") {
                    val principal = call.principal<JWTPrincipal>()
                        ?: throw UnauthorizedException("Authentication required")
                    val userId = UUID.fromString(principal.payload.subject)
                    val user = authService.getCurrentUser(userId)
                    call.respond(HttpStatusCode.OK, user.toResponseDto())
                }
            }
        }
    }
}
