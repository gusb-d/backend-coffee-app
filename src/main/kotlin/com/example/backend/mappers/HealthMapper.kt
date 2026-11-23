package com.example.backend.mappers

import com.example.backend.dtos.HealthResponseDto
import com.example.backend.models.HealthCheck

fun HealthCheck.toResponseDto(): HealthResponseDto = HealthResponseDto(
    status = status.name,
    database = databaseStatus.name,
    timestamp = checkedAt.toString(),
)
