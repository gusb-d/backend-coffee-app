package com.example.backend.auth.service.impl;

import com.example.backend.auth.dto.ProviderLoginRequestDto;
import com.example.backend.auth.dto.RefreshTokenRequestDto;
import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.AuthProviderInfo;
import com.example.backend.auth.model.AuthSession;
import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.auth.provider.IdentityProviderRegistry;
import com.example.backend.auth.provider.IdentityProviderService;
import com.example.backend.auth.service.AuthService;
import com.example.backend.auth.service.TokenService;
import com.example.backend.common.exception.ForbiddenException;
import com.example.backend.common.exception.ResourceNotFoundException;
import com.example.backend.common.exception.UnauthorizedException;
import com.example.backend.common.exception.ValidationException;
import com.example.backend.user.model.User;
import com.example.backend.user.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Orchestrates authentication. Token verification against the provider happens outside
 * any database transaction; persistence is delegated to UserAccountService.
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final IdentityProviderRegistry identityProviderRegistry;
    private final UserAccountService userAccountService;
    private final TokenService tokenService;

    @Override
    public List<AuthProviderInfo> getAvailableProviders() {
        return identityProviderRegistry.findAll().stream()
                .map(IdentityProviderService::getPublicInfo)
                .toList();
    }

    @Override
    public AuthSession loginWithProvider(String providerId, ProviderLoginRequestDto request) {
        IdentityProviderService providerService = AuthProvider.fromId(providerId)
                .flatMap(identityProviderRegistry::find)
                .orElseThrow(() -> new ValidationException(
                        "Authentication provider '" + providerId + "' is not available"));

        ExternalIdentity externalIdentity = providerService.verifyIdToken(request.idToken());
        if (!externalIdentity.emailVerified()) {
            throw new UnauthorizedException("Email address is not verified by the provider");
        }

        User user = userAccountService.recordLogin(externalIdentity);
        return createSession(user);
    }

    @Override
    public AuthSession refresh(RefreshTokenRequestDto request) {
        UUID userId = tokenService.verifyRefreshToken(request.refreshToken());
        User user = userAccountService.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid or expired"));

        if (!user.isActive()) {
            throw new ForbiddenException("User account is disabled");
        }
        return createSession(user);
    }

    @Override
    public User getCurrentUser(UUID userId) {
        return userAccountService.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AuthSession createSession(User user) {
        return new AuthSession(tokenService.generateTokens(user), user);
    }
}
