package com.example.backend.system.model;

import java.time.Instant;

public record Greeting(String message, Instant createdAt) {
}
