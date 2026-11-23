package com.example.backend.repositories.impl

import com.example.backend.config.DatabaseFactory
import com.example.backend.database.tables.UserIdentitiesTable
import com.example.backend.exceptions.ConflictException
import com.example.backend.mappers.toUserIdentity
import com.example.backend.models.AuthProvider
import com.example.backend.models.NewUserIdentity
import com.example.backend.models.UserIdentity
import com.example.backend.repositories.UserIdentityRepository
import org.jetbrains.exposed.exceptions.ExposedSQLException
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class UserIdentityRepositoryImpl(private val databaseFactory: DatabaseFactory) : UserIdentityRepository {

    override suspend fun findByProviderAndSubject(provider: AuthProvider, providerSubject: String): UserIdentity? =
        databaseFactory.dbQuery {
            UserIdentitiesTable.selectAll()
                .where {
                    (UserIdentitiesTable.provider eq provider) and
                        (UserIdentitiesTable.providerSubject eq providerSubject)
                }
                .singleOrNull()
                ?.toUserIdentity()
        }

    override suspend fun create(newIdentity: NewUserIdentity): UserIdentity {
        val now = OffsetDateTime.now(ZoneOffset.UTC)
        val identityId = UUID.randomUUID()

        try {
            databaseFactory.dbQuery {
                UserIdentitiesTable.insert {
                    it[id] = identityId
                    it[userId] = newIdentity.userId
                    it[provider] = newIdentity.provider
                    it[providerSubject] = newIdentity.providerSubject
                    it[email] = newIdentity.email
                    it[createdAt] = now
                    it[lastUsedAt] = now
                }
            }
        } catch (exception: ExposedSQLException) {
            if (exception.isUniqueViolation()) throw ConflictException("This identity is already linked to a user")
            throw exception
        }

        return UserIdentity(
            id = identityId,
            userId = newIdentity.userId,
            provider = newIdentity.provider,
            providerSubject = newIdentity.providerSubject,
            email = newIdentity.email,
            createdAt = now.toInstant(),
            lastUsedAt = now.toInstant(),
        )
    }

    override suspend fun markAsUsed(identity: UserIdentity, email: String) {
        databaseFactory.dbQuery {
            UserIdentitiesTable.update({ UserIdentitiesTable.id eq identity.id }) {
                it[UserIdentitiesTable.email] = email
                it[lastUsedAt] = OffsetDateTime.now(ZoneOffset.UTC)
            }
        }
    }
}
