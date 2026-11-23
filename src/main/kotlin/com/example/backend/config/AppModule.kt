package com.example.backend.config

import com.example.backend.controllers.HealthController
import com.example.backend.controllers.HelloController
import com.example.backend.services.HealthService
import com.example.backend.services.HelloService
import com.example.backend.services.impl.HealthServiceImpl
import com.example.backend.services.impl.HelloServiceImpl
import org.koin.dsl.module

fun appModule(databaseConfig: DatabaseConfig) = module {
    // Infrastructure
    single { DatabaseFactory(databaseConfig) }

    // Services
    single<HelloService> { HelloServiceImpl() }
    single<HealthService> { HealthServiceImpl(get()) }

    // Controllers
    single { HelloController(get()) }
    single { HealthController(get()) }
}
