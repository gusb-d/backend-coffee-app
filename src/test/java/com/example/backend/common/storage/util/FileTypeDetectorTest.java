package com.example.backend.common.storage.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class FileTypeDetectorTest {

    @Test
    void shouldDetectJpeg() {
        byte[] content = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00};
        assertThat(FileTypeDetector.detect(content)).contains(FileTypeDetector.IMAGE_JPEG);
    }

    @Test
    void shouldDetectPng() {
        byte[] content = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        assertThat(FileTypeDetector.detect(content)).contains(FileTypeDetector.IMAGE_PNG);
    }

    @Test
    void shouldDetectWebp() {
        byte[] content = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.ISO_8859_1);
        assertThat(FileTypeDetector.detect(content)).contains(FileTypeDetector.IMAGE_WEBP);
    }

    @Test
    void shouldDetectPdf() {
        assertThat(FileTypeDetector.detect("%PDF-1.7 ...".getBytes(StandardCharsets.US_ASCII)))
                .contains(FileTypeDetector.APPLICATION_PDF);
    }

    @Test
    void shouldDetectXmlWithBomAndWhitespace() {
        byte[] xml = "\uFEFF  <?xml version=\"1.0\"?><cfdi:Comprobante/>".getBytes(StandardCharsets.UTF_8);
        assertThat(FileTypeDetector.detect(xml)).contains(FileTypeDetector.APPLICATION_XML);
    }

    @Test
    void shouldRejectUnknownContent() {
        assertThat(FileTypeDetector.detect("MZ executable".getBytes(StandardCharsets.US_ASCII))).isEmpty();
        assertThat(FileTypeDetector.detect(new byte[0])).isEmpty();
    }
}
