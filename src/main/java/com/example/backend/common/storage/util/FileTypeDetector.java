package com.example.backend.common.storage.util;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

/**
 * Detects the real type of a file from its first bytes ("magic numbers").
 * The Content-Type sent by the client is never trusted.
 */
public final class FileTypeDetector {

    public static final String IMAGE_JPEG = "image/jpeg";
    public static final String IMAGE_PNG = "image/png";
    public static final String IMAGE_WEBP = "image/webp";
    public static final String APPLICATION_PDF = "application/pdf";
    public static final String APPLICATION_XML = "application/xml";

    private static final Map<String, String> EXTENSIONS = Map.of(
            IMAGE_JPEG, "jpg",
            IMAGE_PNG, "png",
            IMAGE_WEBP, "webp",
            APPLICATION_PDF, "pdf",
            APPLICATION_XML, "xml");

    private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] RIFF_SIGNATURE = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] WEBP_SIGNATURE = "WEBP".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] XML_SIGNATURE = "<?xml".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private FileTypeDetector() {
    }

    public static Optional<String> detect(byte[] content) {
        if (content == null || content.length == 0) {
            return Optional.empty();
        }
        if (startsWith(content, 0, JPEG_SIGNATURE)) {
            return Optional.of(IMAGE_JPEG);
        }
        if (startsWith(content, 0, PNG_SIGNATURE)) {
            return Optional.of(IMAGE_PNG);
        }
        if (startsWith(content, 0, RIFF_SIGNATURE) && startsWith(content, 8, WEBP_SIGNATURE)) {
            return Optional.of(IMAGE_WEBP);
        }
        if (startsWith(content, 0, PDF_SIGNATURE)) {
            return Optional.of(APPLICATION_PDF);
        }
        if (startsWith(content, skipBomAndWhitespace(content), XML_SIGNATURE)) {
            return Optional.of(APPLICATION_XML);
        }
        return Optional.empty();
    }

    public static String extensionOf(String contentType) {
        return EXTENSIONS.getOrDefault(contentType, "bin");
    }

    private static int skipBomAndWhitespace(byte[] content) {
        int index = startsWith(content, 0, UTF8_BOM) ? UTF8_BOM.length : 0;
        while (index < content.length && Character.isWhitespace(content[index])) {
            index++;
        }
        return index;
    }

    private static boolean startsWith(byte[] content, int offset, byte[] signature) {
        if (content.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (content[offset + i] != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
