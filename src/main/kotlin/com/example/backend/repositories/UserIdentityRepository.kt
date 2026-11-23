package com.example.backend.repositories

import com.example.backend.models.AuthProvider
import com.example.backend.models.NewUserIdentity
import com.example.backend.models.UserIdentity

interface UserIdentityRepository {
    suspend fun findByProviderAndSubject(provider: AuthProvider, providerSubject: String): UserIdentity?
    suspend fun create(newIdentity: NewUserIdentity): UserIdentity
    suspend fun markAsUsed(identity: UserIdentity, email: String)
}
