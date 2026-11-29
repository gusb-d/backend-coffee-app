package com.example.backend.auth.service;

import com.example.backend.auth.dto.ProviderLoginRequestDto;
import com.example.backend.auth.dto.RefreshTokenRequestDto;
import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.AuthSession;
import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.auth.provider.IdentityProviderRegistry;
import com.example.backend.auth.service.impl.AuthServiceImpl;
import com.example.backend.common.exception.ForbiddenException;
import com.example.backend.common.exception.UnauthorizedException;
import com.example.backend.common.exception.ValidationException;
import com.example.backend.support.FakeIdentityProviderService;
import com.example.backend.support.TestFixtures;
import com.example.backend.user.model.User;
import com.example.backend.user.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserAccountService userAccountService;

    private FakeIdentityProviderService googleProvider;
    private AuthService authService;

    private final ExternalIdentity googleIdentity = TestFixtures.googleIdentity();
    private final ProviderLoginRequestDto validRequest = new ProviderLoginRequestDto("valid-token");
    private final User user = TestFixtures.user("john.doe@example.com");

    @BeforeEach
    void setUp() {
        googleProvider = new FakeIdentityProviderService();
        googleProvider.register("valid-token", googleIdentity);
        authService = new AuthServiceImpl(
                new IdentityProviderRegistry(List.of(googleProvider)),
                userAccountService,
                TestFixtures.tokenService());
    }

    @Test
    void loginShouldRecordLoginAndReturnTokens() {
        when(userAccountService.recordLogin(googleIdentity)).thenReturn(user);

        AuthSession session = authService.loginWithProvider("google", validRequest);

        assertThat(session.user()).isEqualTo(user);
        assertThat(session.tokens().accessToken()).isNotBlank();
        assertThat(session.tokens().refreshToken()).isNotBlank();
    }

    @Test
    void providerIdShouldBeCaseInsensitive() {
        when(userAccountService.recordLogin(googleIdentity)).thenReturn(user);

        assertThat(authService.loginWithProvider("GOOGLE", validRequest)).isNotNull();
    }

    @Test
    void loginShouldFailForUnsupportedProvider() {
        assertThatThrownBy(() -> authService.loginWithProvider("myspace", validRequest))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void loginShouldFailWithInvalidToken() {
        assertThatThrownBy(() -> authService.loginWithProvider("google", new ProviderLoginRequestDto("forged")))
                .isInstanceOf(UnauthorizedException.class);
        verify(userAccountService, never()).recordLogin(any());
    }

    @Test
    void loginShouldFailWhenEmailIsNotVerified() {
        ExternalIdentity unverified = new ExternalIdentity(
                AuthProvider.GOOGLE, "other", "other@example.com", false, "Other", null);
        googleProvider.register("unverified-token", unverified);

        assertThatThrownBy(() -> authService.loginWithProvider("google", new ProviderLoginRequestDto("unverified-token")))
                .isInstanceOf(UnauthorizedException.class);
        verify(userAccountService, never()).recordLogin(any());
    }

    @Test
    void refreshShouldIssueNewTokens() {
        when(userAccountService.recordLogin(googleIdentity)).thenReturn(user);
        when(userAccountService.findById(user.getId())).thenReturn(Optional.of(user));
        AuthSession session = authService.loginWithProvider("google", validRequest);

        AuthSession refreshed = authService.refresh(new RefreshTokenRequestDto(session.tokens().refreshToken()));

        assertThat(refreshed.user().getId()).isEqualTo(user.getId());
    }

    @Test
    void refreshShouldRejectAccessToken() {
        when(userAccountService.recordLogin(googleIdentity)).thenReturn(user);
        AuthSession session = authService.loginWithProvider("google", validRequest);

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenRequestDto(session.tokens().accessToken())))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void refreshShouldFailWhenUserIsDisabled() {
        when(userAccountService.recordLogin(googleIdentity)).thenReturn(user);
        AuthSession session = authService.loginWithProvider("google", validRequest);
        user.setActive(false);
        when(userAccountService.findById(user.getId())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenRequestDto(session.tokens().refreshToken())))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void availableProvidersShouldListEnabledProviders() {
        assertThat(authService.getAvailableProviders())
                .extracting(info -> info.provider())
                .containsExactly(AuthProvider.GOOGLE);
    }
}
