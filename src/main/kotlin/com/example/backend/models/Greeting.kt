package com.example.backend.models

import java.time.Instant

data class Greeting(
    val message: String,
    val createdAt: Instant,
)
