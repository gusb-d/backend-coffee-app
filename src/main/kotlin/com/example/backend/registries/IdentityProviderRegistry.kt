package com.example.backend.registries

import com.example.backend.models.AuthProvider
import com.example.backend.services.IdentityProviderService

/** Holds the identity providers enabled by configuration. */
class IdentityProviderRegistry(providers: List<IdentityProviderService>) {

    private val providersByType: Map<AuthProvider, IdentityProviderService> =
        providers.associateBy { it.provider }

    fun find(provider: AuthProvider): IdentityProviderService? = providersByType[provider]

    fun all(): List<IdentityProviderService> = providersByType.values.toList()
}
