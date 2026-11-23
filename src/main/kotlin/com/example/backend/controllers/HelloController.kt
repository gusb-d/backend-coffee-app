package com.example.backend.controllers

import com.example.backend.mappers.toResponseDto
import com.example.backend.services.HelloService
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

class HelloController(private val helloService: HelloService) {

    fun registerRoutes(route: Route) {
        route.get("/hello") {
            val name = call.request.queryParameters["name"]
            val greeting = helloService.getGreeting(name)
            call.respond(HttpStatusCode.OK, greeting.toResponseDto())
        }
    }
}
