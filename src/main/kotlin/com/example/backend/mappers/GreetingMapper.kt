package com.example.backend.mappers

import com.example.backend.dtos.HelloResponseDto
import com.example.backend.models.Greeting

fun Greeting.toResponseDto(): HelloResponseDto = HelloResponseDto(
    message = message,
    timestamp = createdAt.toString(),
)
