package com.example.backend.fakes

import com.example.backend.exceptions.ConflictException
import com.example.backend.models.NewUser
import com.example.backend.models.User
import com.example.backend.repositories.UserRepository
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class FakeUserRepository : UserRepository {

    private val users = ConcurrentHashMap<UUID, User>()

    override suspend fun findById(id: UUID): User? = users[id]

    override suspend fun findByEmail(email: String): User? = users.values.firstOrNull { it.email == email }

    override suspend fun existsByEmail(email: String): Boolean = findByEmail(email) != null

    override suspend fun create(newUser: NewUser): User {
        if (existsByEmail(newUser.email)) throw ConflictException("A user with this email already exists")
        val now = Instant.now()
        val user = User(
            id = UUID.randomUUID(),
            email = newUser.email,
            passwordHash = newUser.passwordHash,
            fullName = newUser.fullName,
            role = newUser.role,
            isActive = true,
            createdAt = now,
            updatedAt = now,
        )
        users[user.id] = user
        return user
    }

    fun deactivate(email: String) {
        val user = users.values.first { it.email == email }
        users[user.id] = user.copy(isActive = false)
    }
}
