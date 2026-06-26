package com.example.tmp.payload.request;

public record DocumentCreationRequest(
        String code,

        String title,

        String description,

        String category,

        String fileName
) {
}
