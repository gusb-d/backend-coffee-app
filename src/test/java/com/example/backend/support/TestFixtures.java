package com.example.backend.support;

import com.example.backend.auth.model.AuthProvider;
import com.example.backend.auth.model.ExternalIdentity;
import com.example.backend.auth.service.impl.TokenServiceImpl;
import com.example.backend.security.config.JwtProperties;
import com.example.backend.user.model.User;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public final class TestFixtures {

    public static final JwtProperties JWT_PROPERTIES = new JwtProperties(
            "test-secret-that-is-at-least-32-characters-long",
            "test-issuer",
            "test-audience",
            Duration.ofMinutes(15),
            Duration.ofDays(7));

    private TestFixtures() {
    }

    public static TokenServiceImpl tokenService() {
        SecretKey key = new SecretKeySpec(JWT_PROPERTIES.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return new TokenServiceImpl(new NimbusJwtEncoder(new ImmutableSecret<>(key)), key, JWT_PROPERTIES);
    }

    public static ExternalIdentity googleIdentity() {
        return new ExternalIdentity(
                AuthProvider.GOOGLE,
                "google-subject-123",
                "John.Doe@Example.com",
                true,
                "John Doe",
                "https://example.com/avatar.png");
    }

    public static User user(String email) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail(email);
        user.setFullName("John Doe");
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
        return user;
    }
}
