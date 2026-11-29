package com.example.backend.user.service;

import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.user.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountService {

    /**
     * Finds or creates the user that owns the external identity, links the identity,
     * refreshes the profile data and records the login time.
     *
     * @throws com.example.backend.common.exception.ForbiddenException when the user is disabled
     */
    User recordLogin(ExternalIdentity externalIdentity);

    Optional<User> findById(UUID userId);
}
