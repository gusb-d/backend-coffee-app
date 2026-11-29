package com.example.backend.system.controller;

import com.example.backend.common.exception.GlobalExceptionHandler;
import com.example.backend.common.web.ApiPaths;
import com.example.backend.system.mapper.GreetingMapper;
import com.example.backend.system.service.impl.HelloServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Isolated web test: no Spring context, database or security needed. */
class HelloControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new HelloController(new HelloServiceImpl(), new GreetingMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnDefaultGreeting() throws Exception {
        mockMvc.perform(get(ApiPaths.API_V1 + "/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, World!"));
    }

    @Test
    void shouldReturnPersonalizedGreeting() throws Exception {
        mockMvc.perform(get(ApiPaths.API_V1 + "/hello").param("name", "Carlos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, Carlos!"));
    }

    @Test
    void shouldReturnBadRequestWhenNameIsTooLong() throws Exception {
        mockMvc.perform(get(ApiPaths.API_V1 + "/hello").param("name", "a".repeat(60)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
