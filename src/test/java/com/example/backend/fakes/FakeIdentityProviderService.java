package com.example.backend.fakes;

import com.example.backend.exceptions.UnauthorizedException;
import com.example.backend.models.AuthProvider;
import com.example.backend.models.AuthProviderInfo;
import com.example.backend.models.ExternalIdentity;
import com.example.backend.services.IdentityProviderService;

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
