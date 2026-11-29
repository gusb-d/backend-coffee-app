package com.example.backend.common.storage.model;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;

/** File received from the client, decoupled from the web layer. */
public record FileUpload(String originalFileName, byte[] content) {

    public static FileUpload from(MultipartFile multipartFile) {
        try {
            return new FileUpload(multipartFile.getOriginalFilename(), multipartFile.getBytes());
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read uploaded file", exception);
        }
    }

    public boolean isEmpty() {
        return content == null || content.length == 0;
    }
}
