package com.example.tmp.converter;

import com.example.tmp.entity.UserEntity;
import com.example.tmp.payload.response.UserResponse;

import java.util.List;

public final class UserConverter {

    public static UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getRole(),
                entity.getAvatarS3Key()
        );
    }

    public static List<UserResponse> toResponses(List<UserEntity> entities) {
        return entities.stream().map(UserConverter::toResponse).toList();
    }
}
