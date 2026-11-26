package com.example.backend.services;

import com.example.backend.models.AuthProvider;
import com.example.backend.models.AuthProviderInfo;
import com.example.backend.models.ExternalIdentity;

/**
 * Strategy for an external identity provider (Google, Microsoft, Apple...).
 * Each implementation verifies the provider's ID token and returns a normalized identity.
 * Spring discovers every implementation automatically: adding a provider = adding a new @Service.
 */
public interface IdentityProviderService {

    AuthProvider getProvider();

    /** A provider is only exposed when it is configured. */
    boolean isEnabled();

    AuthProviderInfo getPublicInfo();

    /**
     * @throws com.example.backend.exceptions.UnauthorizedException when the token is not valid
     * @throws com.example.backend.exceptions.ForbiddenException    when the account is not allowed
     */
    ExternalIdentity verifyIdToken(String idToken);
}
