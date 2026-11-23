package com.example.backend.repositories

import com.example.backend.models.NewUser
import com.example.backend.models.User
import java.util.UUID

interface UserRepository {
    suspend fun findById(id: UUID): User?
    suspend fun findByEmail(email: String): User?
    suspend fun create(newUser: NewUser): User

    /** Refreshes profile data coming from the identity provider and records the login time. */
    suspend fun updateLoginInfo(userId: UUID, fullName: String, avatarUrl: String?): User
}
