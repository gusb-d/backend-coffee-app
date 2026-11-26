package com.example.backend.services.impl;

import com.example.backend.config.JwtProperties;
import com.example.backend.exceptions.UnauthorizedException;
import com.example.backend.models.AuthTokens;
import com.example.backend.models.User;
import com.example.backend.security.JwtClaims;
import com.example.backend.security.JwtDecoderFactory;
import com.example.backend.security.TokenType;
import com.example.backend.services.TokenService;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TokenServiceImpl implements TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder refreshTokenDecoder;
    private final JwtProperties jwtProperties;

    public TokenServiceImpl(JwtEncoder jwtEncoder, SecretKey jwtSecretKey, JwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
        this.refreshTokenDecoder = JwtDecoderFactory.create(jwtSecretKey, jwtProperties, TokenType.REFRESH);
    }

    @Override
    public AuthTokens generateTokens(User user) {
        Instant now = Instant.now();
        return new AuthTokens(
                buildToken(user, TokenType.ACCESS, now, jwtProperties.accessTokenExpiration()),
                buildToken(user, TokenType.REFRESH, now, jwtProperties.refreshTokenExpiration()),
                jwtProperties.accessTokenExpiration().toSeconds());
    }

    @Override
    public UUID verifyRefreshToken(String refreshToken) {
        try {
            return UUID.fromString(refreshTokenDecoder.decode(refreshToken).getSubject());
        } catch (JwtException | IllegalArgumentException | NullPointerException exception) {
            throw new UnauthorizedException("Refresh token is invalid or expired");
        }
    }

    private String buildToken(User user, TokenType tokenType, Instant issuedAt, Duration timeToLive) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .audience(List.of(jwtProperties.audience()))
                .subject(user.getId().toString())
                .id(UUID.randomUUID().toString())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(timeToLive))
                .claim(JwtClaims.EMAIL, user.getEmail())
                .claim(JwtClaims.ROLE, user.getRole().name())
                .claim(JwtClaims.TOKEN_TYPE, tokenType.getValue())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
