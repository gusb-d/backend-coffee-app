package com.example.backend.services

import com.example.backend.config.JwtConfig
import com.example.backend.dtos.ProviderLoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.exceptions.ForbiddenException
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.exceptions.ValidationException
import com.example.backend.fakes.FakeIdentityProviderService
import com.example.backend.fakes.FakeUserIdentityRepository
import com.example.backend.fakes.FakeUserRepository
import com.example.backend.models.AuthProvider
import com.example.backend.models.ExternalIdentity
import com.example.backend.models.NewUser
import com.example.backend.registries.IdentityProviderRegistry
import com.example.backend.services.impl.AuthServiceImpl
import com.example.backend.services.impl.TokenServiceImpl
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AuthServiceImplTest {

    private lateinit var userRepository: FakeUserRepository
    private lateinit var userIdentityRepository: FakeUserIdentityRepository
    private lateinit var googleProvider: FakeIdentityProviderService
    private lateinit var authService: AuthService

    private val jwtConfig = JwtConfig(
        secret = "test-secret-that-is-at-least-32-characters-long",
        issuer = "test-issuer",
        audience = "test-audience",
        realm = "test",
        accessTokenExpirationMinutes = 15,
        refreshTokenExpirationDays = 7,
    )

    private val googleIdentity = ExternalIdentity(
        provider = AuthProvider.GOOGLE,
        subject = "google-subject-123",
        email = "John.Doe@Example.com",
        emailVerified = true,
        fullName = "John Doe",
        avatarUrl = "https://example.com/avatar.png",
    )

    private val validRequest = ProviderLoginRequestDto(idToken = "valid-token")

    @BeforeTest
    fun setUp() {
        userRepository = FakeUserRepository()
        userIdentityRepository = FakeUserIdentityRepository()
        googleProvider = FakeIdentityProviderService().apply { register("valid-token", googleIdentity) }
        authService = AuthServiceImpl(
            userRepository = userRepository,
            userIdentityRepository = userIdentityRepository,
            identityProviderRegistry = IdentityProviderRegistry(listOf(googleProvider)),
            tokenService = TokenServiceImpl(jwtConfig),
        )
    }

    @Test
    fun `first login should create user and identity with normalized email`() = runTest {
        val session = authService.loginWithProvider("google", validRequest)

        assertEquals("john.doe@example.com", session.user.email)
        assertEquals("John Doe", session.user.fullName)
        assertNotNull(session.user.lastLoginAt)
        assertTrue(session.tokens.accessToken.isNotBlank())
        assertEquals(1, userRepository.count)
        assertEquals(1, userIdentityRepository.count)
    }

    @Test
    fun `second login should reuse the same user`() = runTest {
        val first = authService.loginWithProvider("google", validRequest)
        val second = authService.loginWithProvider("google", validRequest)

        assertEquals(first.user.id, second.user.id)
        assertEquals(1, userRepository.count)
        assertEquals(1, userIdentityRepository.count)
    }

    @Test
    fun `login should link identity to existing user with same email`() = runTest {
        val existingUser = userRepository.create(
            NewUser(email = "john.doe@example.com", fullName = "Johnny", avatarUrl = null)
        )

        val session = authService.loginWithProvider("google", validRequest)

        assertEquals(existingUser.id, session.user.id)
        assertEquals(1, userRepository.count)
        assertEquals(1, userIdentityRepository.count)
    }

    @Test
    fun `provider id should be case insensitive`() = runTest {
        assertNotNull(authService.loginWithProvider("GOOGLE", validRequest))
    }

    @Test
    fun `login should fail for unsupported provider`() = runTest {
        assertFailsWith<ValidationException> { authService.loginWithProvider("myspace", validRequest) }
    }

    @Test
    fun `login should fail with invalid token`() = runTest {
        assertFailsWith<UnauthorizedException> {
            authService.loginWithProvider("google", ProviderLoginRequestDto(idToken = "forged-token"))
        }
    }

    @Test
    fun `login should fail with blank token`() = runTest {
        assertFailsWith<ValidationException> {
            authService.loginWithProvider("google", ProviderLoginRequestDto(idToken = " "))
        }
    }

    @Test
    fun `login should fail when email is not verified`() = runTest {
        googleProvider.register("unverified-token", googleIdentity.copy(subject = "other", emailVerified = false))

        assertFailsWith<UnauthorizedException> {
            authService.loginWithProvider("google", ProviderLoginRequestDto(idToken = "unverified-token"))
        }
    }

    @Test
    fun `login should fail when user is disabled`() = runTest {
        authService.loginWithProvider("google", validRequest)
        userRepository.deactivate("john.doe@example.com")

        assertFailsWith<ForbiddenException> { authService.loginWithProvider("google", validRequest) }
    }

    @Test
    fun `refresh should issue new tokens with a valid refresh token`() = runTest {
        val session = authService.loginWithProvider("google", validRequest)

        val refreshed = authService.refresh(RefreshTokenRequestDto(session.tokens.refreshToken))

        assertEquals(session.user.id, refreshed.user.id)
    }

    @Test
    fun `refresh should reject an access token`() = runTest {
        val session = authService.loginWithProvider("google", validRequest)

        assertFailsWith<UnauthorizedException> {
            authService.refresh(RefreshTokenRequestDto(session.tokens.accessToken))
        }
    }

    @Test
    fun `available providers should list enabled providers`() {
        val providers = authService.getAvailableProviders()

        assertEquals(listOf(AuthProvider.GOOGLE), providers.map { it.provider })
    }
}
