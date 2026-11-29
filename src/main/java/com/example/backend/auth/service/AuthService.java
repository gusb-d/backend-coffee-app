package com.example.backend.auth.service;

import com.example.backend.auth.dto.ProviderLoginRequestDto;
import com.example.backend.auth.dto.RefreshTokenRequestDto;
import com.example.backend.auth.model.AuthProviderInfo;
import com.example.backend.auth.model.AuthSession;
import com.example.backend.user.model.User;

import java.util.List;
import java.util.UUID;

public interface AuthService {

    List<AuthProviderInfo> getAvailableProviders();

    AuthSession loginWithProvider(String providerId, ProviderLoginRequestDto request);

    AuthSession refresh(RefreshTokenRequestDto request);

    User getCurrentUser(UUID userId);
}
