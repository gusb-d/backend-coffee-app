package com.example.backend.models

import java.time.Instant
import java.util.UUID

/** Links a user to an account in an external identity provider. */
data class UserIdentity(
    val id: UUID,
    val userId: UUID,
    val provider: AuthProvider,
    val providerSubject: String,
    val email: String,
    val createdAt: Instant,
    val lastUsedAt: Instant,
)

data class NewUserIdentity(
    val userId: UUID,
    val provider: AuthProvider,
    val providerSubject: String,
    val email: String,
)

/** Identity verified by an external provider, before it is linked to a local user. */
data class ExternalIdentity(
    val provider: AuthProvider,
    val subject: String,
    val email: String,
    val emailVerified: Boolean,
    val fullName: String,
    val avatarUrl: String?,
)
