package com.example.backend.auth.provider.impl;

import com.example.backend.auth.config.GoogleAuthProperties;
import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.AuthProviderInfo;
import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.auth.provider.IdentityProviderService;
import com.example.backend.common.exception.ForbiddenException;
import com.example.backend.common.exception.UnauthorizedException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Verifies Google ID tokens: signature (Google public keys, cached by the library), issuer,
 * audience (our client id) and expiration. Optionally restricts Google Workspace domains.
 */
@Slf4j
@Service
public class GoogleIdentityProviderServiceImpl implements IdentityProviderService {

    private final GoogleAuthProperties googleAuthProperties;
    private final GoogleIdTokenVerifier verifier;

    public GoogleIdentityProviderServiceImpl(GoogleAuthProperties googleAuthProperties) {
        this.googleAuthProperties = googleAuthProperties;
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(List.of(googleAuthProperties.clientId()))
                .build();
    }

    @Override
    public AuthProvider getProvider() {
        return AuthProvider.GOOGLE;
    }

    @Override
    public boolean isEnabled() {
        return googleAuthProperties.isEnabled();
    }

    @Override
    public AuthProviderInfo getPublicInfo() {
        return new AuthProviderInfo(getProvider(), googleAuthProperties.clientId());
    }

    @Override
    public ExternalIdentity verifyIdToken(String idToken) {
        GoogleIdToken.Payload payload = verify(idToken).getPayload();
        ensureAllowedDomain(payload.getHostedDomain());

        String email = payload.getEmail();
        if (email == null || email.isBlank()) {
            throw new UnauthorizedException("Google account has no email address");
        }

        return new ExternalIdentity(
                getProvider(),
                payload.getSubject(),
                email,
                Boolean.TRUE.equals(payload.getEmailVerified()),
                resolveFullName(payload, email),
                payload.get("picture") instanceof String picture ? picture : null);
    }

    private GoogleIdToken verify(String idToken) {
        GoogleIdToken googleIdToken;
        try {
            googleIdToken = verifier.verify(idToken);
        } catch (Exception exception) {
            log.warn("Google ID token verification failed: {}", exception.getMessage());
            googleIdToken = null;
        }

        if (googleIdToken == null) {
            throw new UnauthorizedException("Google ID token is invalid or expired");
        }
        return googleIdToken;
    }

    private void ensureAllowedDomain(String hostedDomain) {
        List<String> allowedDomains = googleAuthProperties.allowedDomains();
        if (allowedDomains.isEmpty()) {
            return;
        }
        if (hostedDomain == null || !allowedDomains.contains(hostedDomain.toLowerCase(Locale.ROOT))) {
            throw new ForbiddenException("Your Google account domain is not allowed to sign in");
        }
    }

    private static String resolveFullName(GoogleIdToken.Payload payload, String email) {
        if (payload.get("name") instanceof String name && !name.isBlank()) {
            return name;
        }
        return email.substring(0, email.indexOf('@'));
    }
}
