package com.example.tmp.service;

import com.example.tmp.entity.UserEntity;
import com.example.tmp.payload.request.UserCreationRequest;
import com.example.tmp.payload.request.UserUpdateRequest;
import com.example.tmp.payload.response.UserResponse;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    Optional<UserEntity> getUserByUsername(String username);

    UserResponse createUser(UserCreationRequest request);

    void updateUserById(Long id, UserUpdateRequest request);

    void deleteUserById(Long id);
}
