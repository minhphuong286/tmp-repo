package com.example.tmp.payload.response;

import com.example.tmp.enums.Status;

import java.time.LocalDateTime;

public record DocumentResponse(
        Long id,

        String code,

        String title,

        String description,

        String category,

        Status status,

        String fileName,

        LocalDateTime createdAt,

        Long createdBy
) {
}
