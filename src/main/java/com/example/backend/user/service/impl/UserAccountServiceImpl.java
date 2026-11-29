package com.example.backend.user.service.impl;

import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.common.exception.ForbiddenException;
import com.example.backend.user.config.AdminProperties;
import com.example.backend.user.model.User;
import com.example.backend.user.model.UserIdentity;
import com.example.backend.user.model.UserRole;
import com.example.backend.user.repository.UserIdentityRepository;
import com.example.backend.user.repository.UserRepository;
import com.example.backend.user.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService {

    private final UserRepository userRepository;
    private final UserIdentityRepository userIdentityRepository;
    private final AdminProperties adminProperties;

    /**
     * 1. Known identity (provider + subject) -> its user.
     * 2. Unknown identity but a user with the same verified email exists -> link it to that user.
     * 3. Otherwise -> create a new user and link the identity.
     * Everything runs in one transaction; changes to managed entities are saved on commit.
     */
    @Override
    @Transactional
    public User recordLogin(ExternalIdentity externalIdentity) {
        String email = normalizeEmail(externalIdentity.email());
        Instant now = Instant.now();

        User user = userIdentityRepository
                .findByProviderAndProviderSubject(externalIdentity.provider(), externalIdentity.subject())
                .map(identity -> {
                    identity.setEmail(email);
                    identity.setLastUsedAt(now);
                    return identity.getUser();
                })
                .orElseGet(() -> linkNewIdentity(externalIdentity, email, now));

        if (!user.isActive()) {
            throw new ForbiddenException("User account is disabled");
        }

        user.setFullName(externalIdentity.fullName());
        user.setAvatarUrl(externalIdentity.avatarUrl());
        user.setLastLoginAt(now);
        promoteToAdminIfConfigured(user);
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UUID userId) {
        return userRepository.findById(userId);
    }

    /** Emails listed in ADMIN_EMAILS get the ADMIN role (it is never removed automatically). */
    private void promoteToAdminIfConfigured(User user) {
        if (user.getRole() != UserRole.ADMIN && adminProperties.isAdmin(user.getEmail())) {
            user.setRole(UserRole.ADMIN);
        }
    }

    private User linkNewIdentity(ExternalIdentity externalIdentity, String email, Instant now) {
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(newUser(externalIdentity, email)));

        UserIdentity identity = new UserIdentity();
        identity.setUser(user);
        identity.setProvider(externalIdentity.provider());
        identity.setProviderSubject(externalIdentity.subject());
        identity.setEmail(email);
        identity.setLastUsedAt(now);
        userIdentityRepository.save(identity);

        return user;
    }

    private static User newUser(ExternalIdentity externalIdentity, String email) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(externalIdentity.fullName());
        user.setAvatarUrl(externalIdentity.avatarUrl());
        return user;
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
