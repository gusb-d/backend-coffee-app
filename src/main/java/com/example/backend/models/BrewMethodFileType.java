package com.example.backend.models;

import com.example.backend.files.FileTypeDetector;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/** Files that can be attached to a brew method and the types each one accepts. */
@Getter
@RequiredArgsConstructor
public enum BrewMethodFileType {
    IMAGE("image", Set.of(
            FileTypeDetector.IMAGE_JPEG, FileTypeDetector.IMAGE_PNG, FileTypeDetector.IMAGE_WEBP)),
    // Mexican invoices (CFDI) come as XML + PDF
    INVOICE("invoice", Set.of(
            FileTypeDetector.APPLICATION_PDF, FileTypeDetector.APPLICATION_XML,
            FileTypeDetector.IMAGE_JPEG, FileTypeDetector.IMAGE_PNG, FileTypeDetector.IMAGE_WEBP)),
    PURCHASE_PHOTO("purchase-photo", Set.of(
            FileTypeDetector.IMAGE_JPEG, FileTypeDetector.IMAGE_PNG, FileTypeDetector.IMAGE_WEBP));

    private final String path;
    private final Set<String> allowedContentTypes;

    public static Optional<BrewMethodFileType> fromPath(String path) {
        return Arrays.stream(values())
                .filter(type -> type.path.equalsIgnoreCase(path))
                .findFirst();
    }
}
