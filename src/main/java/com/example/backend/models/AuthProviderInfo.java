package com.example.backend.models;

/** Public information the frontend needs to render a provider's sign-in button. */
public record AuthProviderInfo(AuthProvider provider, String clientId) {
}
