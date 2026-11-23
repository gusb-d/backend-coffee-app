package com.example.backend.models

/** Supported external identity providers. Add new entries here (and in the DB check constraint). */
enum class AuthProvider(val id: String) {
    GOOGLE("google");

    companion object {
        fun fromId(id: String): AuthProvider? = entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

/** Public information the frontend needs to render a provider's sign-in button. */
data class AuthProviderInfo(
    val provider: AuthProvider,
    val clientId: String,
)
