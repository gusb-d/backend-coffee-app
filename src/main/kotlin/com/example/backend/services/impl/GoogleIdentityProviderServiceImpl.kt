package com.example.backend.services.impl

import com.example.backend.config.GoogleAuthConfig
import com.example.backend.exceptions.ForbiddenException
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.models.AuthProvider
import com.example.backend.models.AuthProviderInfo
import com.example.backend.models.ExternalIdentity
import com.example.backend.services.IdentityProviderService
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

/**
 * Verifies Google ID tokens: signature (Google public keys, cached), issuer,
 * audience (our client id) and expiration. Optionally restricts Google Workspace domains.
 */
class GoogleIdentityProviderServiceImpl(
    private val googleAuthConfig: GoogleAuthConfig,
) : IdentityProviderService {

    private val logger = LoggerFactory.getLogger(GoogleIdentityProviderServiceImpl::class.java)

    override val provider: AuthProvider = AuthProvider.GOOGLE

    private val verifier: GoogleIdTokenVerifier =
        GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance())
            .setAudience(listOf(googleAuthConfig.clientId))
            .build()

    override fun publicInfo(): AuthProviderInfo =
        AuthProviderInfo(provider = provider, clientId = googleAuthConfig.clientId)

    override suspend fun verifyIdToken(idToken: String): ExternalIdentity {
        val googleIdToken = verify(idToken)
            ?: throw UnauthorizedException("Google ID token is invalid or expired")

        val payload = googleIdToken.payload
        ensureAllowedDomain(payload.hostedDomain)

        val email = payload.email
            ?: throw UnauthorizedException("Google account has no email address")

        return ExternalIdentity(
            provider = provider,
            subject = payload.subject,
            email = email,
            emailVerified = payload.emailVerified == true,
            fullName = (payload["name"] as? String)?.takeIf { it.isNotBlank() } ?: email.substringBefore("@"),
            avatarUrl = payload["picture"] as? String,
        )
    }

    // The verifier may fetch Google's public keys over HTTP: run it on the IO dispatcher
    private suspend fun verify(idToken: String): GoogleIdToken? = withContext(Dispatchers.IO) {
        try {
            verifier.verify(idToken)
        } catch (exception: Exception) {
            logger.warn("Google ID token verification failed: {}", exception.message)
            null
        }
    }

    private fun ensureAllowedDomain(hostedDomain: String?) {
        val allowedDomains = googleAuthConfig.allowedDomains
        if (allowedDomains.isEmpty()) return

        if (hostedDomain == null || hostedDomain.lowercase() !in allowedDomains) {
            throw ForbiddenException("Your Google account domain is not allowed to sign in")
        }
    }
}
