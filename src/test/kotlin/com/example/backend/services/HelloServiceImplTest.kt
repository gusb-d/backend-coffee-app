package com.example.backend.services

import com.example.backend.exceptions.ValidationException
import com.example.backend.services.impl.HelloServiceImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HelloServiceImplTest {

    private val helloService = HelloServiceImpl()

    @Test
    fun `should return default greeting when name is null`() {
        assertEquals("Hello, World!", helloService.getGreeting(null).message)
    }

    @Test
    fun `should return default greeting when name is blank`() {
        assertEquals("Hello, World!", helloService.getGreeting("   ").message)
    }

    @Test
    fun `should return personalized greeting when name is provided`() {
        assertEquals("Hello, Ana!", helloService.getGreeting(" Ana ").message)
    }

    @Test
    fun `should throw validation exception when name is too long`() {
        assertFailsWith<ValidationException> {
            helloService.getGreeting("a".repeat(HelloServiceImpl.MAX_NAME_LENGTH + 1))
        }
    }
}
