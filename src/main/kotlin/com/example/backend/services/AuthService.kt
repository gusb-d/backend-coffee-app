package com.example.backend.services

import com.example.backend.dtos.LoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.dtos.RegisterRequestDto
import com.example.backend.models.AuthSession
import com.example.backend.models.User
import java.util.UUID

interface AuthService {
    suspend fun register(request: RegisterRequestDto): AuthSession
    suspend fun login(request: LoginRequestDto): AuthSession
    suspend fun refresh(request: RefreshTokenRequestDto): AuthSession
    suspend fun getCurrentUser(userId: UUID): User
}
