package com.example.tmp.payload.request;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record DocumentCreationRequest(
        String code,

        String title,

        String description,

        String category,

        @NotNull
        MultipartFile file
) {
}
