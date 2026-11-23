package com.example.backend.repositories.impl

import com.example.backend.config.DatabaseFactory
import com.example.backend.database.tables.UsersTable
import com.example.backend.exceptions.ConflictException
import com.example.backend.mappers.toUser
import com.example.backend.models.NewUser
import com.example.backend.models.User
import com.example.backend.repositories.UserRepository
import org.jetbrains.exposed.exceptions.ExposedSQLException
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class UserRepositoryImpl(private val databaseFactory: DatabaseFactory) : UserRepository {

    override suspend fun findById(id: UUID): User? = databaseFactory.dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.id eq id }
            .singleOrNull()
            ?.toUser()
    }

    override suspend fun findByEmail(email: String): User? = databaseFactory.dbQuery {
        UsersTable.selectAll()
            .where { UsersTable.email eq email }
            .singleOrNull()
            ?.toUser()
    }

    override suspend fun existsByEmail(email: String): Boolean = databaseFactory.dbQuery {
        !UsersTable.selectAll()
            .where { UsersTable.email eq email }
            .empty()
    }

    override suspend fun create(newUser: NewUser): User {
        val now = OffsetDateTime.now(ZoneOffset.UTC)
        val userId = UUID.randomUUID()

        try {
            databaseFactory.dbQuery {
                UsersTable.insert {
                    it[id] = userId
                    it[email] = newUser.email
                    it[passwordHash] = newUser.passwordHash
                    it[fullName] = newUser.fullName
                    it[role] = newUser.role
                    it[isActive] = true
                    it[createdAt] = now
                    it[updatedAt] = now
                }
            }
        } catch (exception: ExposedSQLException) {
            if (exception.sqlState == UNIQUE_VIOLATION_SQL_STATE) {
                throw ConflictException("A user with this email already exists")
            }
            throw exception
        }

        return User(
            id = userId,
            email = newUser.email,
            passwordHash = newUser.passwordHash,
            fullName = newUser.fullName,
            role = newUser.role,
            isActive = true,
            createdAt = now.toInstant(),
            updatedAt = now.toInstant(),
        )
    }

    private companion object {
        const val UNIQUE_VIOLATION_SQL_STATE = "23505"
    }
}
