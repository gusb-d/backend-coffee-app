package com.example.backend.system.mapper;

import com.example.backend.system.dto.HealthResponseDto;
import com.example.backend.system.model.HealthCheck;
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
