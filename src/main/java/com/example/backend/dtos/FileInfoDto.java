package com.example.backend.dtos;

/** Attached file. Download it with an authenticated GET to {@code url}. */
public record FileInfoDto(String url, String contentType, String fileName, Long sizeBytes) {
}
