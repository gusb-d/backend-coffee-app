package com.example.backend.services;

import com.example.backend.models.Greeting;

public interface HelloService {

    Greeting getGreeting(String name);
}
