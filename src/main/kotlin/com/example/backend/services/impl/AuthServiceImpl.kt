package com.example.backend.services.impl

import com.example.backend.dtos.LoginRequestDto
import com.example.backend.dtos.RefreshTokenRequestDto
import com.example.backend.dtos.RegisterRequestDto
import com.example.backend.exceptions.ConflictException
import com.example.backend.exceptions.ForbiddenException
import com.example.backend.exceptions.ResourceNotFoundException
import com.example.backend.exceptions.UnauthorizedException
import com.example.backend.models.AuthSession
import com.example.backend.models.NewUser
import com.example.backend.models.User
import com.example.backend.repositories.UserRepository
import com.example.backend.services.AuthService
import com.example.backend.services.PasswordService
import com.example.backend.services.TokenService
import com.example.backend.validators.AuthValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val passwordService: PasswordService,
    private val tokenService: TokenService,
) : AuthService {

    // Used to keep response time similar when the email does not exist (prevents user enumeration)
    private val dummyPasswordHash: String by lazy { passwordService.hash("dummy-password-for-timing") }

    override suspend fun register(request: RegisterRequestDto): AuthSession {
        AuthValidator.validate(request)

        val email = normalizeEmail(request.email)
        if (userRepository.existsByEmail(email)) {
            throw ConflictException("A user with this email already exists")
        }

        val user = userRepository.create(
            NewUser(
                email = email,
                passwordHash = hashPassword(request.password),
                fullName = request.fullName.trim(),
            )
        )
        return createSession(user)
    }

    override suspend fun login(request: LoginRequestDto): AuthSession {
        AuthValidator.validate(request)

        val user = userRepository.findByEmail(normalizeEmail(request.email))
        val passwordMatches = verifyPassword(request.password, user?.passwordHash)

        if (user == null || !passwordMatches) {
            throw UnauthorizedException(INVALID_CREDENTIALS_MESSAGE)
        }
        ensureIsActive(user)

        return createSession(user)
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

    // BCrypt is CPU-intensive: keep it off the request-handling threads
    private suspend fun hashPassword(plainPassword: String): String =
        withContext(Dispatchers.Default) { passwordService.hash(plainPassword) }

    private suspend fun verifyPassword(plainPassword: String, passwordHash: String?): Boolean =
        withContext(Dispatchers.Default) {
            passwordService.verify(plainPassword, passwordHash ?: dummyPasswordHash)
        }

    private fun createSession(user: User): AuthSession =
        AuthSession(tokens = tokenService.generateTokens(user), user = user)

    private fun ensureIsActive(user: User) {
        if (!user.isActive) throw ForbiddenException("User account is disabled")
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()

    private companion object {
        const val INVALID_CREDENTIALS_MESSAGE = "Invalid email or password"
    }
}
