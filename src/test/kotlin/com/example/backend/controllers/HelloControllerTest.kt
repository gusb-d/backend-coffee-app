package com.example.backend.controllers

import com.example.backend.plugins.API_V1_PREFIX
import com.example.backend.plugins.configureSerialization
import com.example.backend.plugins.configureStatusPages
import com.example.backend.services.impl.HelloServiceImpl
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HelloControllerTest {

    @Test
    fun `should return default greeting`() = testApplication {
        setUpTestApplication()

        val response = client.get("$API_V1_PREFIX/hello")

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Hello, World!"))
    }

    @Test
    fun `should return personalized greeting`() = testApplication {
        setUpTestApplication()

        val response = client.get("$API_V1_PREFIX/hello?name=Carlos")

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Hello, Carlos!"))
    }

    @Test
    fun `should return bad request when name is too long`() = testApplication {
        setUpTestApplication()

        val response = client.get("$API_V1_PREFIX/hello?name=${"a".repeat(60)}")

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    // Isolated module: no database or DI container needed for this controller
    private fun ApplicationTestBuilder.setUpTestApplication() {
        environment { config = MapApplicationConfig() }
        application { configureTestModule() }
    }

    private fun Application.configureTestModule() {
        configureSerialization()
        configureStatusPages()
        val helloController = HelloController(HelloServiceImpl())
        routing {
            route(API_V1_PREFIX) { helloController.registerRoutes(this) }
        }
    }
}
