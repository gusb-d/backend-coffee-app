package com.example.backend.models;

/** Identity verified by an external provider, before it is linked to a local user. */
public record ExternalIdentity(
        AuthProvider provider,
        String subject,
        String email,
        boolean emailVerified,
        String fullName,
        String avatarUrl
) {
}
