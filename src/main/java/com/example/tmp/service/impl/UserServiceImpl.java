package com.example.tmp.service.impl;

import com.example.tmp.config.PasswordEncoder;
import com.example.tmp.converter.UserConverter;
import com.example.tmp.entity.UserEntity;
import com.example.tmp.payload.request.UserCreationRequest;
import com.example.tmp.payload.request.UserUpdateRequest;
import com.example.tmp.payload.response.UserResponse;
import com.example.tmp.repository.UserRepository;
import com.example.tmp.service.S3Service;
import com.example.tmp.service.UserService;
import com.example.tmp.util.FileValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository repository;

    private final PasswordEncoder passwordEncoder;

    private final S3Service s3Service;

    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024L; //  2 MB
    private static final String AVATAR_FOLDER = "avatars"; //  2 MB

    @Override
    public List<UserResponse> getAllUsers() {
        List<UserEntity> entities = repository.findAll();
        return entities.stream().map(entity -> {
            entity.setAvatarS3Key(s3Service.resolveUrl(entity.getAvatarS3Key()));
            return UserConverter.toResponse(entity);
        }).toList();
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

    @Override
    public void updateUserAvatar(Long userId, MultipartFile file) {
        Optional<UserEntity> user = repository.findById(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        UserEntity userEntity = user.get();
        final String oldAvatarKey = userEntity.getAvatarS3Key();

        FileValidationUtils.validateMimeType(file, Set.of("image/jpeg", "image/png"));
        FileValidationUtils.validateFileSize(file, MAX_AVATAR_SIZE);

        final String validFileName = FileValidationUtils.sanitizeFileName(file.getOriginalFilename());
        byte[] compressedBytes = compressAvatar(file);

        String newAvatarKey = s3Service.uploadFile(compressedBytes, validFileName, "image/jpeg", AVATAR_FOLDER);

        try {
            userEntity.setAvatarS3Key(newAvatarKey);
            repository.save(userEntity);
        } catch (Exception e) {
            log.error("Failed to save new avatar key for userId={}, rolling back S3 upload", userId, e);
            deleteOldAvatar(newAvatarKey); // compensate — remove the just-uploaded file
            throw new RuntimeException("Failed to update avatar, please try again", e);
        }

        // Delete old avatar AFTER DB save succeeds
        deleteOldAvatar(oldAvatarKey);
    }

    private void deleteOldAvatar(String oldKey) {
        if (oldKey == null || oldKey.isBlank()) {
            return;
        }
        try {
            s3Service.deleteFile(oldKey);
            log.info("Deleted old avatar from S3, key={}", oldKey);
        } catch (Exception e) {
            // Can be cleaned up later via a scheduled S3 orphan cleanup job
            log.warn("Failed to delete old avatar from S3, key={}. Will require manual cleanup.", oldKey, e);
        }
    }

    private byte[] compressAvatar(MultipartFile file) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Thumbnails.of(file.getInputStream())
                    .size(256, 256)
                    .outputFormat("jpg")
                    .outputQuality(0.85)
                    .toOutputStream(outputStream);

            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to compress avatar image", e);
        }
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
