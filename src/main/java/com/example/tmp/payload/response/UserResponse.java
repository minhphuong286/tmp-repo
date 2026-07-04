package com.example.tmp.payload.response;

import com.example.tmp.enums.Role;

public record UserResponse(
        Long id,

        String username,

        Role role,

        String avatarUrl
) {
}
