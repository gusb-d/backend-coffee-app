package com.example.backend.common.storage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(String localPath) {

    public StorageProperties {
        localPath = (localPath == null || localPath.isBlank()) ? "./storage" : localPath.trim();
    }
}
