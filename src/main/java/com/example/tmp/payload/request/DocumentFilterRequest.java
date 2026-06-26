package com.example.tmp.payload.request;

import com.example.tmp.enums.Status;

public record DocumentFilterRequest(
        Status status,
        String category,
        String search,
        int page,
        int size,
        String sortBy,
        String sortDir
) {
    public DocumentFilterRequest {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        if (sortBy == null || sortBy.isBlank()) sortBy = "createdAt";
        if (sortDir == null || sortDir.isBlank()) sortDir = "desc";
    }
}
