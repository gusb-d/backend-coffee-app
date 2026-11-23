package com.example.backend.validators

import com.example.backend.dtos.LoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.dtos.RegisterRequestDto
import com.example.backend.exceptions.ValidationException

object AuthValidator {

    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PASSWORD_LENGTH = 72 // BCrypt limit
    const val MAX_EMAIL_LENGTH = 255
    const val MAX_FULL_NAME_LENGTH = 150

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validate(request: RegisterRequestDto) {
        val errors = buildMap {
            validateEmail(request.email)?.let { put("email", it) }
            validatePassword(request.password)?.let { put("password", it) }
            when {
                request.fullName.isBlank() -> put("fullName", "Full name is required")
                request.fullName.length > MAX_FULL_NAME_LENGTH ->
                    put("fullName", "Full name must not exceed $MAX_FULL_NAME_LENGTH characters")
            }
        }
        throwIfInvalid(errors)
    }

    fun validate(request: LoginRequestDto) {
        val errors = buildMap {
            if (request.email.isBlank()) put("email", "Email is required")
            if (request.password.isBlank()) put("password", "Password is required")
        }
        throwIfInvalid(errors)
    }

    fun validate(request: RefreshTokenRequestDto) {
        if (request.refreshToken.isBlank()) {
            throw ValidationException("Validation failed", mapOf("refreshToken" to "Refresh token is required"))
        }
    }

    private fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email is required"
        email.length > MAX_EMAIL_LENGTH -> "Email must not exceed $MAX_EMAIL_LENGTH characters"
        !emailRegex.matches(email.trim()) -> "Email format is invalid"
        else -> null
    }

    private fun validatePassword(password: String): String? = when {
        password.length < MIN_PASSWORD_LENGTH -> "Password must be at least $MIN_PASSWORD_LENGTH characters"
        password.length > MAX_PASSWORD_LENGTH -> "Password must not exceed $MAX_PASSWORD_LENGTH characters"
        password.none { it.isUpperCase() } -> "Password must contain at least one uppercase letter"
        password.none { it.isLowerCase() } -> "Password must contain at least one lowercase letter"
        password.none { it.isDigit() } -> "Password must contain at least one digit"
        else -> null
    }

    private fun throwIfInvalid(errors: Map<String, String>) {
        if (errors.isNotEmpty()) throw ValidationException("Validation failed", errors)
    }
}
