package com.example.tmp.service.impl;

import com.example.tmp.config.PasswordEncoder;
import com.example.tmp.converter.UserConverter;
import com.example.tmp.entity.UserEntity;
import com.example.tmp.payload.request.UserCreationRequest;
import com.example.tmp.payload.request.UserUpdateRequest;
import com.example.tmp.payload.response.UserResponse;
import com.example.tmp.repository.UserRepository;
import com.example.tmp.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository repository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponse> getAllUsers() {
        return UserConverter.toResponses(repository.findAll());
    }

    @Override
    public UserResponse getUserById(Long id) {
        Optional<UserEntity> user = repository.findById(id);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        return UserConverter.toResponse(user.get());
    }

    @Override
    public Optional<UserEntity> getUserByUsername(String username) {
        return repository.findByUsername(username);
    }

    @Transactional
    @Override
    public UserResponse createUser(UserCreationRequest request) {
        UserEntity entity = new UserEntity();
        entity.setUsername(request.username());
        entity.setPassword(passwordEncoder.encoder().encode(request.password()));
        entity.setRole(request.role());
        var user = repository.save(entity);
        log.info("User {} created", user.getId());
        return UserConverter.toResponse(user);
    }

    @Transactional
    @Override
    public void updateUserById(Long id, UserUpdateRequest request) {
        Optional<UserEntity> user = repository.findById(id);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        UserEntity entity = user.get();
        if (!entity.getUsername().equals(request.username())) {
            entity.setUsername(request.username());
        }
        if (!entity.getRole().equals(request.role())) {
            entity.setRole(request.role());
        }
        var updatedUser = repository.save(entity);
        log.info("User {} updated", updatedUser.getId());
    }

    @Transactional
    @Override
    public void deleteUserById(Long id) {
        try {
            repository.deleteById(id);
            log.info("User {} deleted", id);
        } catch (Exception e) {
            log.info("User {} delete failed", id, e);
        }
    }

}
