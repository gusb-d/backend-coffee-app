package com.example.backend.services

interface PasswordService {
    fun hash(plainPassword: String): String
    fun verify(plainPassword: String, passwordHash: String): Boolean
}
