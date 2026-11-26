package com.example.backend.mappers;

import com.example.backend.dtos.HelloResponseDto;
import com.example.backend.models.Greeting;
import org.springframework.stereotype.Component;

@Component
public class GreetingMapper {

    public HelloResponseDto toResponseDto(Greeting greeting) {
        return new HelloResponseDto(greeting.message(), greeting.createdAt().toString());
    }
}
