package com.example.backend.mappers

import com.example.backend.dtos.AuthResponseDto
import com.example.backend.models.AuthSession

fun AuthSession.toResponseDto(): AuthResponseDto = AuthResponseDto(
    accessToken = tokens.accessToken,
    refreshToken = tokens.refreshToken,
    expiresIn = tokens.accessTokenExpiresInSeconds,
    user = user.toResponseDto(),
)
