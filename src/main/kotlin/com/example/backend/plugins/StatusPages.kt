package com.example.backend.plugins

import com.example.backend.dtos.ErrorResponseDto
import com.example.backend.exceptions.ConflictException
import com.example.backend.exceptions.ForbiddenException
import com.example.backend.exceptions.ResourceNotFoundException
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.exceptions.ValidationException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kotlinx.serialization.SerializationException

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respondError(HttpStatusCode.BadRequest, cause.message, cause.errors)
        }
        exception<BadRequestException> { call, _ ->
            call.respondError(HttpStatusCode.BadRequest, "Malformed or incomplete request body")
        }
        exception<SerializationException> { call, _ ->
            call.respondError(HttpStatusCode.BadRequest, "Malformed or incomplete request body")
        }
        exception<UnauthorizedException> { call, cause ->
            call.respondError(HttpStatusCode.Unauthorized, cause.message)
        }
        exception<ForbiddenException> { call, cause ->
            call.respondError(HttpStatusCode.Forbidden, cause.message)
        }
        exception<ResourceNotFoundException> { call, cause ->
            call.respondError(HttpStatusCode.NotFound, cause.message)
        }
        exception<ConflictException> { call, cause ->
            call.respondError(HttpStatusCode.Conflict, cause.message)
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

private suspend fun ApplicationCall.respondError(
    status: HttpStatusCode,
    message: String?,
    details: Map<String, String> = emptyMap(),
) {
    respond(
        status,
        ErrorResponseDto(
            status = status.value,
            error = status.description,
            message = message ?: status.description,
            details = details.ifEmpty { null },
        )
    )
}
