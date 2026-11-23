package com.example.backend.plugins

import com.example.backend.dtos.ErrorResponseDto
import com.example.backend.exceptions.ResourceNotFoundException
import com.example.backend.exceptions.ValidationException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respondError(HttpStatusCode.BadRequest, cause.message)
        }
        exception<ResourceNotFoundException> { call, cause ->
            call.respondError(HttpStatusCode.NotFound, cause.message)
        }
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled exception", cause)
            call.respondError(HttpStatusCode.InternalServerError, "An unexpected error occurred")
        }
        status(HttpStatusCode.NotFound) { call, status ->
            call.respondError(status, "Resource not found")
        }
    }
}

private suspend fun ApplicationCall.respondError(status: HttpStatusCode, message: String?) {
    respond(
        status,
        ErrorResponseDto(
            status = status.value,
            error = status.description,
            message = message ?: status.description,
        )
    )
}
