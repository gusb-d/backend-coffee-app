package com.example.backend.services

import com.example.backend.config.JwtConfig
import com.example.backend.dtos.LoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.dtos.RegisterRequestDto
import com.example.backend.exceptions.ConflictException
import com.example.backend.exceptions.ForbiddenException
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.exceptions.ValidationException
import com.example.backend.fakes.FakePasswordService
import com.example.backend.fakes.FakeUserRepository
import com.example.backend.services.impl.AuthServiceImpl
import com.example.backend.services.impl.TokenServiceImpl
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AuthServiceImplTest {

    private lateinit var userRepository: FakeUserRepository
    private lateinit var authService: AuthService

    private val jwtConfig = JwtConfig(
        secret = "test-secret-that-is-at-least-32-characters-long",
        issuer = "test-issuer",
        audience = "test-audience",
        realm = "test",
        accessTokenExpirationMinutes = 15,
        refreshTokenExpirationDays = 7,
    )

    private val validRegisterRequest = RegisterRequestDto(
        email = "John.Doe@Example.com",
        password = "Password123",
        fullName = "John Doe",
    )

    @BeforeTest
    fun setUp() {
        userRepository = FakeUserRepository()
        authService = AuthServiceImpl(userRepository, FakePasswordService(), TokenServiceImpl(jwtConfig))
    }

    @Test
    fun `register should create user with normalized email and return tokens`() = runTest {
        val session = authService.register(validRegisterRequest)

        assertEquals("john.doe@example.com", session.user.email)
        assertTrue(session.tokens.accessToken.isNotBlank())
        assertTrue(session.tokens.refreshToken.isNotBlank())
        assertEquals(15 * 60L, session.tokens.accessTokenExpiresInSeconds)
    }

    @Test
    fun `register should fail when email already exists`() = runTest {
        authService.register(validRegisterRequest)

        assertFailsWith<ConflictException> { authService.register(validRegisterRequest) }
    }

    @Test
    fun `register should fail when password is weak`() = runTest {
        val exception = assertFailsWith<ValidationException> {
            authService.register(validRegisterRequest.copy(password = "weak"))
        }
        assertTrue(exception.errors.containsKey("password"))
    }

    @Test
    fun `login should succeed with valid credentials`() = runTest {
        authService.register(validRegisterRequest)

        val session = authService.login(LoginRequestDto(email = "john.doe@example.com", password = "Password123"))

        assertEquals("John Doe", session.user.fullName)
    }

    @Test
    fun `login should fail with wrong password`() = runTest {
        authService.register(validRegisterRequest)

        assertFailsWith<UnauthorizedException> {
            authService.login(LoginRequestDto(email = "john.doe@example.com", password = "WrongPassword1"))
        }
    }

    @Test
    fun `login should fail when user does not exist`() = runTest {
        assertFailsWith<UnauthorizedException> {
            authService.login(LoginRequestDto(email = "nobody@example.com", password = "Password123"))
        }
    }

    @Test
    fun `login should fail when user is disabled`() = runTest {
        authService.register(validRegisterRequest)
        userRepository.deactivate("john.doe@example.com")

        assertFailsWith<ForbiddenException> {
            authService.login(LoginRequestDto(email = "john.doe@example.com", password = "Password123"))
        }
    }

    @Test
    fun `refresh should issue new tokens with a valid refresh token`() = runTest {
        val session = authService.register(validRegisterRequest)

        val refreshed = authService.refresh(RefreshTokenRequestDto(session.tokens.refreshToken))

        assertEquals(session.user.id, refreshed.user.id)
    }

    @Test
    fun `refresh should reject an access token`() = runTest {
        val session = authService.register(validRegisterRequest)

        assertFailsWith<UnauthorizedException> {
            authService.refresh(RefreshTokenRequestDto(session.tokens.accessToken))
        }
    }
}
