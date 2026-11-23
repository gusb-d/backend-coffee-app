package com.example.backend.config

import com.example.backend.controllers.AuthController
import com.example.backend.controllers.HealthController
import com.example.backend.controllers.HelloController
import com.example.backend.registries.IdentityProviderRegistry
import com.example.backend.repositories.UserIdentityRepository
import com.example.backend.repositories.UserRepository
import com.example.backend.repositories.impl.UserIdentityRepositoryImpl
import com.example.backend.repositories.impl.UserRepositoryImpl
import com.example.backend.services.AuthService
import com.example.backend.services.HealthService
import com.example.backend.services.HelloService
import com.example.backend.services.IdentityProviderService
import com.example.backend.services.TokenService
import com.example.backend.services.impl.AuthServiceImpl
import com.example.backend.services.impl.GoogleIdentityProviderServiceImpl
import com.example.backend.services.impl.HealthServiceImpl
import com.example.backend.services.impl.HelloServiceImpl
import com.example.backend.services.impl.TokenServiceImpl
import org.koin.dsl.module

fun appModule(appConfig: AppConfig) = module {
    // Configuration & infrastructure
    single { appConfig.jwt }
    single { appConfig.googleAuth }
    single { appConfig.cors }
    single { DatabaseFactory(appConfig.database) }

    // Repositories
    single<UserRepository> { UserRepositoryImpl(get()) }
    single<UserIdentityRepository> { UserIdentityRepositoryImpl(get()) }

    // Identity providers: add new providers (Microsoft, Apple, email...) to this list
    single {
        val providers = buildList<IdentityProviderService> {
            if (appConfig.googleAuth.isEnabled) add(GoogleIdentityProviderServiceImpl(appConfig.googleAuth))
        }
        IdentityProviderRegistry(providers)
    }

    // Services
    single<HelloService> { HelloServiceImpl() }
    single<HealthService> { HealthServiceImpl(get()) }
    single<TokenService> { TokenServiceImpl(get()) }
    single<AuthService> { AuthServiceImpl(get(), get(), get(), get()) }

    // Controllers
    single { HelloController(get()) }
    single { HealthController(get()) }
    single { AuthController(get()) }
}
