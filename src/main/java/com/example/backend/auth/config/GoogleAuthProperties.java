package com.example.backend.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@ConfigurationProperties(prefix = "app.auth.google")
public record GoogleAuthProperties(String clientId, List<String> allowedDomains) {

    public GoogleAuthProperties {
        clientId = clientId == null ? "" : clientId.trim();
        allowedDomains = allowedDomains == null ? List.of() : allowedDomains.stream()
                .filter(Objects::nonNull)
                .map(domain -> domain.trim().toLowerCase(Locale.ROOT))
                .filter(domain -> !domain.isEmpty())
                .toList();
    }

    public boolean isEnabled() {
        return !clientId.isBlank();
    }
}
