package com.example.backend.services.impl

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.auth0.jwt.interfaces.JWTVerifier
import com.example.backend.config.JwtConfig
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.models.AuthTokens
import com.example.backend.models.User
import com.example.backend.security.JwtClaims
import com.example.backend.security.TokenType
import com.example.backend.services.TokenService
import java.time.Duration
import java.time.Instant
import java.util.Date
import java.util.UUID

class TokenServiceImpl(private val jwtConfig: JwtConfig) : TokenService {

    private val algorithm: Algorithm = Algorithm.HMAC256(jwtConfig.secret)
    private val accessTokenTtl: Duration = Duration.ofMinutes(jwtConfig.accessTokenExpirationMinutes)
    private val refreshTokenTtl: Duration = Duration.ofDays(jwtConfig.refreshTokenExpirationDays)

    private val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(jwtConfig.issuer)
        .withAudience(jwtConfig.audience)
        .build()

    override fun generateTokens(user: User): AuthTokens {
        val now = Instant.now()
        return AuthTokens(
            accessToken = buildToken(user, TokenType.ACCESS, now, accessTokenTtl),
            refreshToken = buildToken(user, TokenType.REFRESH, now, refreshTokenTtl),
            accessTokenExpiresInSeconds = accessTokenTtl.seconds,
        )
    }

    override fun accessTokenVerifier(): JWTVerifier = verifier

    override fun verifyRefreshToken(refreshToken: String): UUID {
        val decodedToken = try {
            verifier.verify(refreshToken)
        } catch (exception: JWTVerificationException) {
            throw UnauthorizedException("Refresh token is invalid or expired")
        }

        val tokenType = decodedToken.getClaim(JwtClaims.TOKEN_TYPE).asString()
        if (tokenType != TokenType.REFRESH.value) {
            throw UnauthorizedException("Provided token is not a refresh token")
        }

        return runCatching { UUID.fromString(decodedToken.subject) }
            .getOrElse { throw UnauthorizedException("Refresh token subject is invalid") }
    }

    private fun buildToken(user: User, tokenType: TokenType, issuedAt: Instant, ttl: Duration): String =
        JWT.create()
            .withIssuer(jwtConfig.issuer)
            .withAudience(jwtConfig.audience)
            .withSubject(user.id.toString())
            .withJWTId(UUID.randomUUID().toString())
            .withClaim(JwtClaims.EMAIL, user.email)
            .withClaim(JwtClaims.ROLE, user.role.name)
            .withClaim(JwtClaims.TOKEN_TYPE, tokenType.value)
            .withIssuedAt(Date.from(issuedAt))
            .withExpiresAt(Date.from(issuedAt.plus(ttl)))
            .sign(algorithm)
}
