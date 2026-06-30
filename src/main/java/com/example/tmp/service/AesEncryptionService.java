package com.example.tmp.service;

public interface AesEncryptionService {
    String encrypt(String plainText);

    String decrypt(String cipherText);
}
