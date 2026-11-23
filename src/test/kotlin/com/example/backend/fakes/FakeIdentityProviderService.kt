package com.example.backend.fakes

import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.models.AuthProvider
import com.example.backend.models.AuthProviderInfo
import com.example.backend.models.ExternalIdentity
import com.example.backend.services.IdentityProviderService

/** Accepts the tokens registered with [register] and rejects anything else. */
class FakeIdentityProviderService(
    override val provider: AuthProvider = AuthProvider.GOOGLE,
) : IdentityProviderService {

    private val identitiesByToken = mutableMapOf<String, ExternalIdentity>()

    fun register(idToken: String, identity: ExternalIdentity) {
        identitiesByToken[idToken] = identity
    }

    override fun publicInfo(): AuthProviderInfo = AuthProviderInfo(provider, clientId = "fake-client-id")

    override suspend fun verifyIdToken(idToken: String): ExternalIdentity =
        identitiesByToken[idToken] ?: throw UnauthorizedException("Invalid ID token")
}
