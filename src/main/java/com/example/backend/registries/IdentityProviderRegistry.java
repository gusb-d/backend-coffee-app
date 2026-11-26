package com.example.backend.registries;

import com.example.backend.models.AuthProvider;
import com.example.backend.services.IdentityProviderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Holds the identity providers that are enabled by configuration. */
@Slf4j
@Component
public class IdentityProviderRegistry {

    private final Map<AuthProvider, IdentityProviderService> providers = new EnumMap<>(AuthProvider.class);

    public IdentityProviderRegistry(List<IdentityProviderService> identityProviderServices) {
        identityProviderServices.stream()
                .filter(IdentityProviderService::isEnabled)
                .forEach(service -> providers.put(service.getProvider(), service));

        if (providers.isEmpty()) {
            log.warn("No identity provider is enabled: users will not be able to sign in");
        } else {
            log.info("Enabled identity providers: {}", providers.keySet());
        }
    }

    public Optional<IdentityProviderService> find(AuthProvider provider) {
        return Optional.ofNullable(providers.get(provider));
    }

    public List<IdentityProviderService> findAll() {
        return List.copyOf(providers.values());
    }
}
