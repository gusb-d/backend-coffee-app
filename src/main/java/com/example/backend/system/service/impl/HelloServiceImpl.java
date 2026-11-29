package com.example.backend.system.service.impl;

import com.example.backend.common.exception.ValidationException;
import com.example.backend.system.model.Greeting;
import com.example.backend.system.service.HelloService;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class HelloServiceImpl implements HelloService {

    public static final String DEFAULT_NAME = "World";
    public static final int MAX_NAME_LENGTH = 50;

    @Override
    public Greeting getGreeting(String name) {
        String targetName = (name == null || name.isBlank()) ? DEFAULT_NAME : name.trim();

        if (targetName.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Name must not exceed " + MAX_NAME_LENGTH + " characters");
        }

        return new Greeting("Hello, " + targetName + "!", Instant.now());
    }
}
