package com.example.backend.validators

import com.example.backend.dtos.ProviderLoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.exceptions.ValidationException

object AuthValidator {

    private const val MAX_TOKEN_LENGTH = 8192

    fun validate(request: ProviderLoginRequestDto) {
        validateToken("idToken", request.idToken, "ID token")
    }

    fun validate(request: RefreshTokenRequestDto) {
        validateToken("refreshToken", request.refreshToken, "Refresh token")
    }

    private fun validateToken(field: String, value: String, label: String) {
        val error = when {
            value.isBlank() -> "$label is required"
            value.length > MAX_TOKEN_LENGTH -> "$label is too long"
            else -> null
        }
        if (error != null) throw ValidationException("Validation failed", mapOf(field to error))
    }
}
