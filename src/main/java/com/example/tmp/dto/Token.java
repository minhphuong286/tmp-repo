package com.example.tmp.dto;

import java.util.Date;

public record Token(
    String token,

    Date createdAt,

    Date expireAt
) {
}
