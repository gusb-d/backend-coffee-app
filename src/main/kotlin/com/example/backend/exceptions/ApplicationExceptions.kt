package com.example.backend.exceptions

open class ApplicationException(message: String) : RuntimeException(message)

class ValidationException(
    message: String,
    val errors: Map<String, String> = emptyMap(),
) : ApplicationException(message)

class UnauthorizedException(message: String) : ApplicationException(message)

class ForbiddenException(message: String) : ApplicationException(message)

class ResourceNotFoundException(message: String) : ApplicationException(message)

class ConflictException(message: String) : ApplicationException(message)
