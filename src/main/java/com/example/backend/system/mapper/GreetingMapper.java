package com.example.backend.system.mapper;

import com.example.backend.system.dto.HelloResponseDto;
import com.example.backend.system.model.Greeting;
import org.springframework.stereotype.Component;

@Component
public class GreetingMapper {

    public HelloResponseDto toResponseDto(Greeting greeting) {
        return new HelloResponseDto(greeting.message(), greeting.createdAt().toString());
    }
}
