package com.example.backend.user.service;

import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.common.exception.ForbiddenException;
import com.example.backend.support.TestFixtures;
import com.example.backend.user.config.AdminProperties;
import com.example.backend.user.model.User;
import com.example.backend.user.model.UserIdentity;
import com.example.backend.user.model.UserRole;
import com.example.backend.user.repository.UserIdentityRepository;
import com.example.backend.user.repository.UserRepository;
import com.example.backend.user.service.impl.UserAccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class UserAccountServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserIdentityRepository userIdentityRepository;

    private UserAccountService userAccountService;

    private final ExternalIdentity googleIdentity = TestFixtures.googleIdentity();

    @BeforeEach
    void setUp() {
        userAccountService = new UserAccountServiceImpl(
                userRepository, userIdentityRepository, new AdminProperties(List.of("Admin@Example.com")));
    }

    @Test
    void firstLoginShouldCreateUserAndIdentityWithNormalizedEmail() {
        when(userIdentityRepository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, "google-subject-123"))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = userAccountService.recordLogin(googleIdentity);

        assertThat(user.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(user.getFullName()).isEqualTo("John Doe");
        assertThat(user.getLastLoginAt()).isNotNull();

        ArgumentCaptor<UserIdentity> identityCaptor = ArgumentCaptor.forClass(UserIdentity.class);
        verify(userIdentityRepository).save(identityCaptor.capture());
        assertThat(identityCaptor.getValue().getProviderSubject()).isEqualTo("google-subject-123");
        assertThat(identityCaptor.getValue().getUser()).isSameAs(user);
    }

    @Test
    void loginShouldLinkIdentityToExistingUserWithSameEmail() {
        User existingUser = TestFixtures.user("john.doe@example.com");
        when(userIdentityRepository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, "google-subject-123"))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(existingUser));

        User user = userAccountService.recordLogin(googleIdentity);

        assertThat(user).isSameAs(existingUser);
        verify(userRepository, never()).save(any());
        verify(userIdentityRepository).save(any(UserIdentity.class));
    }

    @Test
    void knownIdentityShouldReuseItsUser() {
        User existingUser = TestFixtures.user("john.doe@example.com");
        UserIdentity identity = new UserIdentity();
        identity.setUser(existingUser);
        when(userIdentityRepository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, "google-subject-123"))
                .thenReturn(Optional.of(identity));

        User user = userAccountService.recordLogin(googleIdentity);

        assertThat(user).isSameAs(existingUser);
        assertThat(identity.getLastUsedAt()).isNotNull();
        verify(userIdentityRepository, never()).save(any());
    }

    @Test
    void loginShouldFailWhenUserIsDisabled() {
        User disabledUser = TestFixtures.user("john.doe@example.com");
        disabledUser.setActive(false);
        UserIdentity identity = new UserIdentity();
        identity.setUser(disabledUser);
        when(userIdentityRepository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, "google-subject-123"))
                .thenReturn(Optional.of(identity));

        assertThatThrownBy(() -> userAccountService.recordLogin(googleIdentity))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void loginShouldPromoteConfiguredAdminEmail() {
        User existingUser = TestFixtures.user("admin@example.com");
        UserIdentity identity = new UserIdentity();
        identity.setUser(existingUser);
        when(userIdentityRepository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, "google-subject-123"))
                .thenReturn(Optional.of(identity));

        User user = userAccountService.recordLogin(googleIdentity);

        assertThat(user.getRole()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    void loginShouldKeepRegularUserRole() {
        User existingUser = TestFixtures.user("john.doe@example.com");
        UserIdentity identity = new UserIdentity();
        identity.setUser(existingUser);
        when(userIdentityRepository.findByProviderAndProviderSubject(AuthProvider.GOOGLE, "google-subject-123"))
                .thenReturn(Optional.of(identity));

        assertThat(userAccountService.recordLogin(googleIdentity).getRole()).isEqualTo(UserRole.USER);
    }
}
