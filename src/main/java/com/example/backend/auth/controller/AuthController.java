package com.example.backend.auth.controller;

import com.example.backend.auth.dto.AuthProviderResponseDto;
import com.example.backend.auth.dto.AuthResponseDto;
import com.example.backend.auth.dto.ProviderLoginRequestDto;
import com.example.backend.auth.dto.RefreshTokenRequestDto;
import com.example.backend.auth.mapper.AuthMapper;
import com.example.backend.auth.service.AuthService;
import com.example.backend.common.web.ApiPaths;
import com.example.backend.user.dto.UserResponseDto;
import com.example.backend.user.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthMapper authMapper;
    private final UserMapper userMapper;

    /** Lists enabled providers so the frontend knows which sign-in buttons to show. */
    @GetMapping("/providers")
    public ResponseEntity<List<AuthProviderResponseDto>> getProviders() {
        List<AuthProviderResponseDto> providers = authService.getAvailableProviders().stream()
                .map(authMapper::toResponseDto)
                .toList();
        return ResponseEntity.ok(providers);
    }

    /** POST /api/v1/auth/login/google  { "idToken": "..." } */
    @PostMapping("/login/{provider}")
    public ResponseEntity<AuthResponseDto> loginWithProvider(
            @PathVariable("provider") String provider,
            @Valid @RequestBody ProviderLoginRequestDto request) {
        return ResponseEntity.ok(authMapper.toResponseDto(authService.loginWithProvider(provider, request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto request) {
        return ResponseEntity.ok(authMapper.toResponseDto(authService.refresh(request)));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(userMapper.toResponseDto(authService.getCurrentUser(userId)));
    }
}
