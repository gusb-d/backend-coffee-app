package com.example.backend.models;

import java.time.Instant;

public record Greeting(String message, Instant createdAt) {
}
