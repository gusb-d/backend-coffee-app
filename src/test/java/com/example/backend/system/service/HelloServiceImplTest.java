package com.example.backend.system.service;

import com.example.backend.common.exception.ValidationException;
import com.example.backend.system.service.impl.HelloServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HelloServiceImplTest {

    private final HelloService helloService = new HelloServiceImpl();

    @Test
    void shouldReturnDefaultGreetingWhenNameIsNull() {
        assertThat(helloService.getGreeting(null).message()).isEqualTo("Hello, World!");
    }

    @Test
    void shouldReturnDefaultGreetingWhenNameIsBlank() {
        assertThat(helloService.getGreeting("   ").message()).isEqualTo("Hello, World!");
    }

    @Test
    void shouldReturnPersonalizedGreetingWhenNameIsProvided() {
        assertThat(helloService.getGreeting(" Ana ").message()).isEqualTo("Hello, Ana!");
    }

    @Test
    void shouldThrowValidationExceptionWhenNameIsTooLong() {
        String longName = "a".repeat(HelloServiceImpl.MAX_NAME_LENGTH + 1);

        assertThatThrownBy(() -> helloService.getGreeting(longName)).isInstanceOf(ValidationException.class);
    }
}
