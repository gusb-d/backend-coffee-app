package com.example.backend.auth.provider;

import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.AuthProviderInfo;
import com.example.backend.auth.model.ExternalIdentity;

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
     * @throws com.example.backend.common.exception.UnauthorizedException when the token is not valid
     * @throws com.example.backend.common.exception.ForbiddenException    when the account is not allowed
     */
    ExternalIdentity verifyIdToken(String idToken);
}
