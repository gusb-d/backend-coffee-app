package com.example.backend.support;

import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.AuthProviderInfo;
import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.auth.provider.IdentityProviderService;
import com.example.backend.common.exception.UnauthorizedException;

import java.util.HashMap;
import java.util.Map;

/** Accepts the tokens registered with {@link #register} and rejects anything else. */
public class FakeIdentityProviderService implements IdentityProviderService {

    private final Map<String, ExternalIdentity> identitiesByToken = new HashMap<>();

    public void register(String idToken, ExternalIdentity identity) {
        identitiesByToken.put(idToken, identity);
    }

    @Override
    public AuthProvider getProvider() {
        return AuthProvider.GOOGLE;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public AuthProviderInfo getPublicInfo() {
        return new AuthProviderInfo(getProvider(), "fake-client-id");
    }

    @Override
    public ExternalIdentity verifyIdToken(String idToken) {
        ExternalIdentity identity = identitiesByToken.get(idToken);
        if (identity == null) {
            throw new UnauthorizedException("Invalid ID token");
        }
        return identity;
    }
}
