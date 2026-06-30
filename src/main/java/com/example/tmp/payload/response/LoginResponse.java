package com.example.tmp.payload.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record LoginResponse(
        String accessToken,

        LocalDateTime accessTokenExpireAt,

        String refreshToken,

        LocalDateTime refreshTokenExpireAt
) {
}
