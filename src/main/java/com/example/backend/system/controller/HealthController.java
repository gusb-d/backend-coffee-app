package com.example.backend.system.controller;

import com.example.backend.common.web.ApiPaths;
import com.example.backend.system.dto.HealthResponseDto;
import com.example.backend.system.mapper.HealthMapper;
import com.example.backend.system.model.HealthCheck;
import com.example.backend.system.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1)
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;
    private final HealthMapper healthMapper;

    @GetMapping("/health")
    public ResponseEntity<HealthResponseDto> getHealth() {
        HealthCheck healthCheck = healthService.checkHealth();
        HttpStatus status = healthCheck.isHealthy() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(healthMapper.toResponseDto(healthCheck));
    }
}
