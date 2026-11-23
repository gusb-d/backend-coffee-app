package com.example.backend.services.impl

import com.example.backend.dtos.ProviderLoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.exceptions.ConflictException
import com.example.backend.exceptions.ForbiddenException
import com.example.backend.exceptions.ResourceNotFoundException
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.exceptions.ValidationException
import com.example.backend.models.AuthProvider
import com.example.backend.models.AuthProviderInfo
import com.example.backend.models.AuthSession
import com.example.backend.models.ExternalIdentity
import com.example.backend.models.NewUser
import com.example.backend.models.NewUserIdentity
import com.example.backend.models.User
import com.example.backend.registries.IdentityProviderRegistry
import com.example.backend.repositories.UserIdentityRepository
import com.example.backend.repositories.UserRepository
import com.example.backend.services.AuthService
import com.example.backend.services.TokenService
import com.example.backend.validators.AuthValidator
import java.util.UUID

class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val userIdentityRepository: UserIdentityRepository,
    private val identityProviderRegistry: IdentityProviderRegistry,
    private val tokenService: TokenService,
) : AuthService {

    override fun getAvailableProviders(): List<AuthProviderInfo> =
        identityProviderRegistry.all().map { it.publicInfo() }

    override suspend fun loginWithProvider(providerId: String, request: ProviderLoginRequestDto): AuthSession {
        AuthValidator.validate(request)

        val providerService = AuthProvider.fromId(providerId)
            ?.let { identityProviderRegistry.find(it) }
            ?: throw ValidationException("Authentication provider '$providerId' is not available")

        val externalIdentity = providerService.verifyIdToken(request.idToken)
        if (!externalIdentity.emailVerified) {
            throw UnauthorizedException("Email address is not verified by the provider")
        }

        val user = resolveUser(externalIdentity)
        ensureIsActive(user)

        val updatedUser = userRepository.updateLoginInfo(
            userId = user.id,
            fullName = externalIdentity.fullName,
            avatarUrl = externalIdentity.avatarUrl,
        )
        return createSession(updatedUser)
    }

    override suspend fun refresh(request: RefreshTokenRequestDto): AuthSession {
        AuthValidator.validate(request)

        val userId = tokenService.verifyRefreshToken(request.refreshToken)
        val user = userRepository.findById(userId)
            ?: throw UnauthorizedException("Refresh token is invalid or expired")
        ensureIsActive(user)

        return createSession(user)
    }

    override suspend fun getCurrentUser(userId: UUID): User =
        userRepository.findById(userId) ?: throw ResourceNotFoundException("User not found")

    /**
     * 1. Known identity (provider + subject) -> its user.
     * 2. Unknown identity but a user with the same verified email exists -> link it to that user.
     * 3. Otherwise -> create a new user and link the identity.
     */
    private suspend fun resolveUser(externalIdentity: ExternalIdentity): User {
        val email = normalizeEmail(externalIdentity.email)

        userIdentityRepository.findByProviderAndSubject(externalIdentity.provider, externalIdentity.subject)
            ?.let { identity ->
                userIdentityRepository.markAsUsed(identity, email)
                return userRepository.findById(identity.userId)
                    ?: throw UnauthorizedException("Linked user no longer exists")
            }

        val user = userRepository.findByEmail(email) ?: createUser(externalIdentity, email)

        try {
            userIdentityRepository.create(
                NewUserIdentity(
                    userId = user.id,
                    provider = externalIdentity.provider,
                    providerSubject = externalIdentity.subject,
                    email = email,
                )
            )
        } catch (exception: ConflictException) {
            // Concurrent first login with the same identity: it is already linked, nothing to do
        }
        return user
    }

    private suspend fun createUser(externalIdentity: ExternalIdentity, email: String): User =
        try {
            userRepository.create(
                NewUser(email = email, fullName = externalIdentity.fullName, avatarUrl = externalIdentity.avatarUrl)
            )
        } catch (exception: ConflictException) {
            // Concurrent first login: the user was created by another request
            userRepository.findByEmail(email) ?: throw exception
        }

    private fun createSession(user: User): AuthSession =
        AuthSession(tokens = tokenService.generateTokens(user), user = user)

    private fun ensureIsActive(user: User) {
        if (!user.isActive) throw ForbiddenException("User account is disabled")
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()
}
