package com.example.backend.auth.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

/** Supported external identity providers. Add new entries here (and in the DB check constraint). */
@Getter
@RequiredArgsConstructor
public enum AuthProvider {
    GOOGLE("google");

    private final String id;

    public static Optional<AuthProvider> fromId(String id) {
        return Arrays.stream(values())
                .filter(provider -> provider.id.equalsIgnoreCase(id))
                .findFirst();
    }
}
