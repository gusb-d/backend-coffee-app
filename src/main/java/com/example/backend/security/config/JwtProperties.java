package com.example.backend.security.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank @Size(min = 32, message = "JWT secret must be at least 32 characters long") String secret,
        @NotBlank String issuer,
        @NotBlank String audience,
        @NotNull @DurationUnit(ChronoUnit.MINUTES) Duration accessTokenExpiration,
        @NotNull @DurationUnit(ChronoUnit.DAYS) Duration refreshTokenExpiration
) {

    // Never expose the secret in logs
    @Override
    public String toString() {
        return "JwtProperties[issuer=%s, audience=%s, secret=****, accessTokenExpiration=%s, refreshTokenExpiration=%s]"
                .formatted(issuer, audience, accessTokenExpiration, refreshTokenExpiration);
    }
}
