package com.example.backend.services;

import com.example.backend.models.ExternalIdentity;
import com.example.backend.models.User;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountService {

    /**
     * Finds or creates the user that owns the external identity, links the identity,
     * refreshes the profile data and records the login time.
     *
     * @throws com.example.backend.exceptions.ForbiddenException when the user is disabled
     */
    User recordLogin(ExternalIdentity externalIdentity);

    Optional<User> findById(UUID userId);
}
