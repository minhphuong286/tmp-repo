package com.example.tmp.service;

import jakarta.annotation.Nullable;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.Duration;

public interface S3Service {
    /**
     * Uploads a file to S3.
     *
     * @param file the multipart file to upload
     * @param folder the specific folder in bucket
     * @return the S3 key (path) under which the file was stored
     */
    String uploadFile(MultipartFile file, @Nullable String folder);

    String uploadFile(byte[] bytes, String fileName, String contentType, @Nullable String folder);

    /**
     * Downloads a file from S3.
     *
     * @param key the S3 key (path) of the file to download
     * @return an InputStream of the file content
     */
    InputStream downloadFile(String key);

    void deleteFile(String key);

    String resolveUrl(String s3Key);

    String generatePresignedUrl(String key, Duration duration);
}
