package com.example.tmp.security;

import com.example.tmp.properties.AesProperties;
import com.example.tmp.service.AesEncryptionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class AesPayloadFilter extends OncePerRequestFilter {

    private final AesEncryptionService aesEncryptionService;
    private final AesProperties aesProperties;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return aesProperties.getEnabledPaths()
                .stream()
                .noneMatch(path::equals);
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // --- 1. Decrypt incoming request body ---
        byte[] rawBody = request.getInputStream().readAllBytes();
        byte[] decryptedBody;

        try {
            JsonNode node = objectMapper.readTree(rawBody);
            String encryptedData = node.get("data").asText();
            String plainJson = aesEncryptionService.decrypt(encryptedData);
            decryptedBody = plainJson.getBytes();
            log.debug("Request payload decrypted successfully for: {}", request.getRequestURI());
        } catch (Exception e) {
            log.warn("Failed to decrypt request payload", e);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid encrypted payload");
            return;
        }

        DecryptedRequestWrapper wrappedRequest =
                new DecryptedRequestWrapper(request, decryptedBody);

        // --- 2. Capture response body ---
        EncryptedResponseWrapper wrappedResponse =
                new EncryptedResponseWrapper(response);

        filterChain.doFilter(wrappedRequest, wrappedResponse);

        // --- 3. Encrypt outgoing response body ---
        try {
            String plainResponseBody = new String(wrappedResponse.getCapturedBody());
            String encryptedResponseBody = aesEncryptionService.encrypt(plainResponseBody);

            ObjectNode encryptedEnvelope = objectMapper.createObjectNode();
            encryptedEnvelope.put("data", encryptedResponseBody);

            byte[] finalBody = objectMapper.writeValueAsBytes(encryptedEnvelope);
            response.setContentType("application/json");
            response.setContentLength(finalBody.length);
            response.getOutputStream().write(finalBody);
            log.debug("Response payload encrypted successfully for: {}", request.getRequestURI());
        } catch (Exception e) {
            log.error("Failed to encrypt response payload", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Encryption error");
        }
    }
}
