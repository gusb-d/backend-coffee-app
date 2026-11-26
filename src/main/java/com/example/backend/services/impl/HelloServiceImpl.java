package com.example.backend.services.impl;

import com.example.backend.exceptions.ValidationException;
import com.example.backend.models.Greeting;
import com.example.backend.services.HelloService;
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
