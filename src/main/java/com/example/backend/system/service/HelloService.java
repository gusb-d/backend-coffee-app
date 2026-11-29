package com.example.backend.system.service;

import com.example.backend.system.model.Greeting;

public interface HelloService {

    Greeting getGreeting(String name);
}
