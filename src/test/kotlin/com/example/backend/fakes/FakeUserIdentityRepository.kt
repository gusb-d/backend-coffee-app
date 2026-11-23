package com.example.backend.fakes

import com.example.backend.exceptions.ConflictException
import com.example.backend.models.AuthProvider
import com.example.backend.models.NewUserIdentity
import com.example.backend.models.UserIdentity
import com.example.backend.repositories.UserIdentityRepository
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class FakeUserIdentityRepository : UserIdentityRepository {

    private val identities = ConcurrentHashMap<UUID, UserIdentity>()

    val count: Int get() = identities.size

    override suspend fun findByProviderAndSubject(provider: AuthProvider, providerSubject: String): UserIdentity? =
        identities.values.firstOrNull { it.provider == provider && it.providerSubject == providerSubject }

    override suspend fun create(newIdentity: NewUserIdentity): UserIdentity {
        if (findByProviderAndSubject(newIdentity.provider, newIdentity.providerSubject) != null) {
            throw ConflictException("This identity is already linked to a user")
        }
        val now = Instant.now()
        val identity = UserIdentity(
            id = UUID.randomUUID(),
            userId = newIdentity.userId,
            provider = newIdentity.provider,
            providerSubject = newIdentity.providerSubject,
            email = newIdentity.email,
            createdAt = now,
            lastUsedAt = now,
        )
        identities[identity.id] = identity
        return identity
    }

    override suspend fun markAsUsed(identity: UserIdentity, email: String) {
        identities[identity.id] = identity.copy(email = email, lastUsedAt = Instant.now())
    }
}
