package com.example.backend.services

import com.example.backend.models.Greeting

interface HelloService {
    fun getGreeting(name: String?): Greeting
}
