package com.example.backend.auth.mapper;

import com.example.backend.auth.dto.AuthProviderResponseDto;
import com.example.backend.auth.dto.AuthResponseDto;
import com.example.backend.auth.model.AuthProviderInfo;
import com.example.backend.auth.model.AuthSession;
import com.example.backend.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthMapper {

    private static final String BEARER_TOKEN_TYPE = "Bearer";

    private final UserMapper userMapper;

    public AuthResponseDto toResponseDto(AuthSession session) {
        return new AuthResponseDto(
                session.tokens().accessToken(),
                session.tokens().refreshToken(),
                BEARER_TOKEN_TYPE,
                session.tokens().accessTokenExpiresInSeconds(),
                userMapper.toResponseDto(session.user()));
    }

    public AuthProviderResponseDto toResponseDto(AuthProviderInfo providerInfo) {
        return new AuthProviderResponseDto(providerInfo.provider().getId(), providerInfo.clientId());
    }
}
