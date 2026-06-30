package com.example.tmp.service.impl;

import com.example.tmp.properties.HmacProperties;
import com.example.tmp.service.HmacSignatureService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class HmacSignatureServiceImpl implements HmacSignatureService {

    private static final String ALGORITHM = "HmacSHA256";
    private final HmacProperties hmacProperties;

    @Override
    public String computeSignature(String body, String timestamp) {
        try {
            // Signature = HMAC-SHA256(timestamp + "." + body)
            String payload = timestamp + "." + body;
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(
                    hmacProperties.getSecretKey().getBytes(), ALGORITHM
            );
            mac.init(keySpec);
            byte[] rawHmac = mac.doFinal(payload.getBytes());
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("HMAC computation failed", e);
        }
    }

    @Override
    public boolean verifySignature(String body, String timestamp, String receivedSignature) {
        String expectedSignature = computeSignature(body, timestamp);
        // Constant-time comparison to prevent timing attacks
        return MessageDigest.isEqual(
                expectedSignature.getBytes(),
                receivedSignature.getBytes()
        );
    }
}
