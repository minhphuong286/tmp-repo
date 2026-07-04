package com.example.tmp.util;

import org.apache.tika.Tika;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

public class FileValidationUtils {

    private static final Tika TIKA = new Tika();

    private FileValidationUtils() {
        // Utility class — no instantiation
    }

    public static void validateMimeType(MultipartFile file, Set<String> allowedTypes) {
        try {
            String detectedType = TIKA.detect(file.getInputStream());
            if (!allowedTypes.contains(detectedType)) {
                throw new IllegalArgumentException(
                        "File type '%s' is not allowed.".formatted(detectedType)
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not read file for MIME type detection", e);
        }
    }

    public static void validateFileSize(MultipartFile file, long maxBytes) {
        if (file.getSize() > maxBytes) {
            throw new IllegalArgumentException(
                    "File size %d bytes exceeds the allowed limit of %d bytes"
                            .formatted(file.getSize(), maxBytes)
            );
        }
    }

    public static String sanitizeFileName(String originalFilename) {
        if (originalFilename == null) return "unnamed";
        // Keep only safe characters
        return originalFilename
                .replaceAll("[^a-zA-Z0-9._-]", "_")
                .toLowerCase();
    }

}
