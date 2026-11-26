package com.example.backend.controllers;

import com.example.backend.dtos.HelloResponseDto;
import com.example.backend.mappers.GreetingMapper;
import com.example.backend.services.HelloService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1)
@RequiredArgsConstructor
public class HelloController {

    private final HelloService helloService;
    private final GreetingMapper greetingMapper;

    @GetMapping("/hello")
    public ResponseEntity<HelloResponseDto> getGreeting(@RequestParam(name = "name", required = false) String name) {
        return ResponseEntity.ok(greetingMapper.toResponseDto(helloService.getGreeting(name)));
    }
}
