package com.example.tmp.payload.response;

import java.time.LocalDateTime;

public record LoginResponse(
        String accessToken,

        LocalDateTime accessTokenExpireAt,

        String refreshToken,

        LocalDateTime refreshTokenExpireAt
) {
}
