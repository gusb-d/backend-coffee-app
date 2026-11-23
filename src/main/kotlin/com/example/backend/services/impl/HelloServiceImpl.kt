package com.example.backend.services.impl

import com.example.backend.exceptions.ValidationException
import com.example.backend.models.Greeting
import com.example.backend.services.HelloService
import java.time.Instant

class HelloServiceImpl : HelloService {

    override fun getGreeting(name: String?): Greeting {
        val targetName = name?.trim().takeUnless { it.isNullOrBlank() } ?: DEFAULT_NAME

        if (targetName.length > MAX_NAME_LENGTH) {
            throw ValidationException("Name must not exceed $MAX_NAME_LENGTH characters")
        }

        return Greeting(
            message = "Hello, $targetName!",
            createdAt = Instant.now(),
        )
    }

    companion object {
        const val DEFAULT_NAME = "World"
        const val MAX_NAME_LENGTH = 50
    }
}
