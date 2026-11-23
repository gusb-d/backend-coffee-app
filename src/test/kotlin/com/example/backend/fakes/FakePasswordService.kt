package com.example.backend.fakes

import com.example.backend.services.PasswordService

/** Fast, deterministic password service for unit tests (BCrypt is intentionally slow). */
class FakePasswordService : PasswordService {
    override fun hash(plainPassword: String): String = "hashed:$plainPassword"
    override fun verify(plainPassword: String, passwordHash: String): Boolean = passwordHash == hash(plainPassword)
}
