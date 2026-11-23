package com.example.backend.fakes

import com.example.backend.exceptions.ConflictException
import com.example.backend.exceptions.ResourceNotFoundException
import com.example.backend.models.NewUser
import com.example.backend.models.User
import com.example.backend.repositories.UserRepository
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class FakeUserRepository : UserRepository {

    private val users = ConcurrentHashMap<UUID, User>()

    val count: Int get() = users.size

    override suspend fun findById(id: UUID): User? = users[id]

    override suspend fun findByEmail(email: String): User? = users.values.firstOrNull { it.email == email }

    override suspend fun create(newUser: NewUser): User {
        if (findByEmail(newUser.email) != null) throw ConflictException("A user with this email already exists")
        val now = Instant.now()
        val user = User(
            id = UUID.randomUUID(),
            email = newUser.email,
            fullName = newUser.fullName,
            avatarUrl = newUser.avatarUrl,
            role = newUser.role,
            isActive = true,
            lastLoginAt = null,
            createdAt = now,
            updatedAt = now,
        )
        users[user.id] = user
        return user
    }

    override suspend fun updateLoginInfo(userId: UUID, fullName: String, avatarUrl: String?): User {
        val user = users[userId] ?: throw ResourceNotFoundException("User not found")
        val now = Instant.now()
        val updated = user.copy(fullName = fullName, avatarUrl = avatarUrl, lastLoginAt = now, updatedAt = now)
        users[userId] = updated
        return updated
    }

    fun deactivate(email: String) {
        val user = users.values.first { it.email == email }
        users[user.id] = user.copy(isActive = false)
    }
}
