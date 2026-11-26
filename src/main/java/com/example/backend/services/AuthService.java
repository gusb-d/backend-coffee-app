package com.example.backend.services;

import com.example.backend.dtos.ProviderLoginRequestDto;
import com.example.backend.dtos.RefreshTokenRequestDto;
import com.example.backend.models.AuthProviderInfo;
import com.example.backend.models.AuthSession;
import com.example.backend.models.User;

import java.util.List;
import java.util.UUID;

public interface AuthService {

    List<AuthProviderInfo> getAvailableProviders();

    AuthSession loginWithProvider(String providerId, ProviderLoginRequestDto request);

    AuthSession refresh(RefreshTokenRequestDto request);

    User getCurrentUser(UUID userId);
}
