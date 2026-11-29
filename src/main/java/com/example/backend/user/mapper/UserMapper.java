package com.example.backend.user.mapper;

import com.example.backend.user.dto.UserResponseDto;
import com.example.backend.user.model.User;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class UserMapper {

    public UserResponseDto toResponseDto(User user) {
        return new UserResponseDto(
                user.getId().toString(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getRole().name(),
                toIsoString(user.getLastLoginAt()),
                toIsoString(user.getCreatedAt()));
    }

    private static String toIsoString(Instant instant) {
        return instant == null ? null : instant.toString();
    }
}
