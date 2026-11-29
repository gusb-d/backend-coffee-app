package com.example.backend.auth.service;

import com.example.backend.auth.model.AuthTokens;
import com.example.backend.common.exception.UnauthorizedException;
import com.example.backend.support.TestFixtures;
import com.example.backend.user.model.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenServiceImplTest {

    private final TokenService tokenService = TestFixtures.tokenService();
    private final User user = TestFixtures.user("john.doe@example.com");

    @Test
    void shouldGenerateAccessAndRefreshTokens() {
        AuthTokens tokens = tokenService.generateTokens(user);

        assertThat(tokens.accessToken()).isNotBlank();
        assertThat(tokens.refreshToken()).isNotBlank().isNotEqualTo(tokens.accessToken());
        assertThat(tokens.accessTokenExpiresInSeconds()).isEqualTo(15 * 60);
    }

    @Test
    void shouldReturnUserIdForValidRefreshToken() {
        AuthTokens tokens = tokenService.generateTokens(user);

        assertThat(tokenService.verifyRefreshToken(tokens.refreshToken())).isEqualTo(user.getId());
    }

    @Test
    void shouldRejectAccessTokenUsedAsRefreshToken() {
        AuthTokens tokens = tokenService.generateTokens(user);

        assertThatThrownBy(() -> tokenService.verifyRefreshToken(tokens.accessToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void shouldRejectTamperedToken() {
        String tampered = tokenService.generateTokens(user).refreshToken() + "x";

        assertThatThrownBy(() -> tokenService.verifyRefreshToken(tampered))
                .isInstanceOf(UnauthorizedException.class);
    }
}
