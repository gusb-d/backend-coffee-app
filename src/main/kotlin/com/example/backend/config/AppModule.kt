package com.example.backend.config

import com.example.backend.controllers.AuthController
import com.example.backend.controllers.HealthController
import com.example.backend.controllers.HelloController
import com.example.backend.repositories.UserRepository
import com.example.backend.repositories.impl.UserRepositoryImpl
import com.example.backend.services.AuthService
import com.example.backend.services.HealthService
import com.example.backend.services.HelloService
import com.example.backend.services.PasswordService
import com.example.backend.services.TokenService
import com.example.backend.services.impl.AuthServiceImpl
import com.example.backend.services.impl.HealthServiceImpl
import com.example.backend.services.impl.HelloServiceImpl
import com.example.backend.services.impl.PasswordServiceImpl
import com.example.backend.services.impl.TokenServiceImpl
import org.koin.dsl.module

fun appModule(databaseConfig: DatabaseConfig, jwtConfig: JwtConfig) = module {
    // Configuration & infrastructure
    single { jwtConfig }
    single { DatabaseFactory(databaseConfig) }

    // Repositories
    single<UserRepository> { UserRepositoryImpl(get()) }

    // Services
    single<HelloService> { HelloServiceImpl() }
    single<HealthService> { HealthServiceImpl(get()) }
    single<PasswordService> { PasswordServiceImpl() }
    single<TokenService> { TokenServiceImpl(get()) }
    single<AuthService> { AuthServiceImpl(get(), get(), get()) }

    // Controllers
    single { HelloController(get()) }
    single { HealthController(get()) }
    single { AuthController(get()) }
}
