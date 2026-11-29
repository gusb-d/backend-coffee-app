package com.example.backend.security.jwt;

import com.example.backend.security.config.JwtProperties;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.List;
import javax.crypto.SecretKey;

/** Builds decoders that validate signature, issuer, audience, expiration and token type. */
public final class JwtDecoderFactory {

    private JwtDecoderFactory() {
    }

    public static JwtDecoder create(SecretKey secretKey, JwtProperties jwtProperties, TokenType expectedType) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> issuerAndTimestamps = JwtValidators.createDefaultWithIssuer(jwtProperties.issuer());
        OAuth2TokenValidator<Jwt> audience = new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD, aud -> aud != null && aud.contains(jwtProperties.audience()));
        OAuth2TokenValidator<Jwt> tokenType = new JwtClaimValidator<String>(
                JwtClaims.TOKEN_TYPE, expectedType.getValue()::equals);

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(List.of(issuerAndTimestamps, audience, tokenType)));
        return decoder;
    }
}
