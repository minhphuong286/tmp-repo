package com.example.tmp.payload.response;

import com.example.tmp.enums.Status;

public record DocCountedByStatusResponse(
    Status status,

    Integer count
) {
}
