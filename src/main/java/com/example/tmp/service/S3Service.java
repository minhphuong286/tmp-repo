package com.example.tmp.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface S3Service {
    /**
     * Uploads a file to S3.
     *
     * @param file the multipart file to upload
     * @return the S3 key (path) under which the file was stored
     */
    String uploadFile(MultipartFile file);

    /**
     * Downloads a file from S3.
     *
     * @param key the S3 key (path) of the file to download
     * @return an InputStream of the file content
     */
    InputStream downloadFile(String key);

}
