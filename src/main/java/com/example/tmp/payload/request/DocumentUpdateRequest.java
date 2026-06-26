package com.example.tmp.payload.request;

import com.example.tmp.enums.Status;

public record DocumentUpdateRequest(
        String title,

        String description,

        Status status,

        String fileName
) {
}
