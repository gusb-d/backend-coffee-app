package com.example.backend.services

import com.example.backend.models.AuthProvider
import com.example.backend.models.AuthProviderInfo
import com.example.backend.models.ExternalIdentity

/**
 * Strategy for an external identity provider (Google, Microsoft, Apple...).
 * Each implementation verifies the provider's ID token and returns a normalized identity.
 */
interface IdentityProviderService {
    val provider: AuthProvider

    fun publicInfo(): AuthProviderInfo

    /** @throws com.example.backend.exceptions.UnauthorizedException when the token is not valid. */
    suspend fun verifyIdToken(idToken: String): ExternalIdentity
}
