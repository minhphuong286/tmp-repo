package com.example.tmp.service;

public interface HmacSignatureService {
    String computeSignature(String body, String timestamp);
    boolean verifySignature(String body, String timestamp, String receivedSignature);
}
