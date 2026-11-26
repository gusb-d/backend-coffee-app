package com.example.backend.repositories;

import com.example.backend.models.AuthProvider;
import com.example.backend.models.UserIdentity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserIdentityRepository extends JpaRepository<UserIdentity, UUID> {

    /** Loads the identity together with its user in a single query. */
    @EntityGraph(attributePaths = "user")
    Optional<UserIdentity> findByProviderAndProviderSubject(AuthProvider provider, String providerSubject);
}
