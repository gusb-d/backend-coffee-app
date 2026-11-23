package com.example.backend.services

import com.example.backend.dtos.ProviderLoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.models.AuthProviderInfo
import com.example.backend.models.AuthSession
import com.example.backend.models.User
import java.util.UUID

interface AuthService {
    fun getAvailableProviders(): List<AuthProviderInfo>
    suspend fun loginWithProvider(providerId: String, request: ProviderLoginRequestDto): AuthSession
    suspend fun refresh(request: RefreshTokenRequestDto): AuthSession
    suspend fun getCurrentUser(userId: UUID): User
}
