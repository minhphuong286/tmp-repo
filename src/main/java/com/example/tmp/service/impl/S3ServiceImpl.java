package com.example.tmp.service.impl;

import com.example.tmp.properties.S3Properties;
import com.example.tmp.service.S3Service;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3ServiceImpl implements S3Service {
    private final S3Properties s3Properties;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;


    @Override
    public String uploadFile(MultipartFile file, @Nullable String folder) {
        String key = buildKey(folder, file.getOriginalFilename());
        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(s3Properties.getBucketName())
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to S3: " + file.getOriginalFilename(), e);
        }

        return key;
    }

    @Override
    public String uploadFile(byte[] bytes, String fileName, String contentType, @Nullable String folder) {
        String key = buildKey(folder, fileName);

        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(key)
                .contentType(contentType)
                .contentLength((long) bytes.length)
                .build();

        s3Client.putObject(putRequest, RequestBody.fromBytes(bytes));
        return key;
    }

    private String buildKey(String folder, String fileName) {
        String uniqueName = UUID.randomUUID() + "_" + fileName;
        if (folder == null || folder.isBlank()) {
            return uniqueName;
        }
        return folder.stripTrailing() + "/" + uniqueName;
    }

    @Override
    public InputStream downloadFile(String key) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(key)
                .build();

        ResponseInputStream<GetObjectResponse> response = s3Client.getObject(getRequest);
        return response;
    }

    @Override
    public void deleteFile(String key) {
        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(key)
                .build();

        s3Client.deleteObject(deleteRequest);
        log.info("Deleted S3 object with key: {}", key);
    }

    @Override
    public String resolveUrl(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) return null;
        return String.format("https://%s.s3.%s.amazonaws.com/%s",
                s3Properties.getBucketName(),
                s3Properties.getRegion(),
                s3Key);
    }

    @Override
    public String generatePresignedUrl(String key, Duration duration) {
        if (key == null || key.isBlank()) return null;
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(s3Properties.getBucketName())
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(duration)
                .getObjectRequest(getRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }
}
