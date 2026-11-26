package com.example.backend.mappers;

import com.example.backend.dtos.HealthResponseDto;
import com.example.backend.models.HealthCheck;
import org.springframework.stereotype.Component;

@Component
public class HealthMapper {

    public HealthResponseDto toResponseDto(HealthCheck healthCheck) {
        return new HealthResponseDto(
                healthCheck.status().name(),
                healthCheck.databaseStatus().name(),
                healthCheck.checkedAt().toString());
    }
}
