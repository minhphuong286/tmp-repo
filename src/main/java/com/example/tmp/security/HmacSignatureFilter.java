package com.example.tmp.security;

import com.example.tmp.properties.HmacProperties;
import com.example.tmp.service.HmacSignatureService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class HmacSignatureFilter extends OncePerRequestFilter {

    private static final String SIGNATURE_HEADER = "X-Signature";
    private static final String TIMESTAMP_HEADER  = "X-Timestamp";
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private final HmacSignatureService hmacSignatureService;
    private final HmacProperties hmacProperties;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Only apply to state-changing methods on /documents paths
        String method = request.getMethod();
        boolean isWriteMethod = HttpMethod.POST.matches(method)
                                || HttpMethod.PUT.matches(method)
                                || HttpMethod.PATCH.matches(method)
                                || HttpMethod.DELETE.matches(method);

        if (!isWriteMethod) return true; // skip GET requests

        String path = request.getRequestURI();
        return hmacProperties.getEnabledPaths()
                .stream()
                .noneMatch(pattern -> PATH_MATCHER.match(pattern, path));
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // --- 1. Extract headers ---
        String receivedSignature = request.getHeader(SIGNATURE_HEADER);
        String timestamp = request.getHeader(TIMESTAMP_HEADER);

        if (receivedSignature == null || timestamp == null) {
            log.warn("Missing signature or timestamp header for: {}", request.getRequestURI());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing X-Signature or X-Timestamp header");
            return;
        }

        // --- 2. Validate timestamp to prevent replay attacks ---
        try {
            long requestTime = Long.parseLong(timestamp);
            long currentTime = Instant.now().getEpochSecond();
            long diff = Math.abs(currentTime - requestTime);

            if (diff > hmacProperties.getTimestampToleranceSeconds()) {
                log.warn("Request timestamp expired. diff={}s for: {}", diff, request.getRequestURI());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Request timestamp expired");
                return;
            }
        } catch (NumberFormatException e) {
            log.warn("Invalid timestamp format: {}", timestamp);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid X-Timestamp format");
            return;
        }

        // --- 3. Cache the body so it can be read again by the controller ---
        CachedBodyRequestWrapper cachedRequest = new CachedBodyRequestWrapper(request);
        String body = new String(cachedRequest.getCachedBody());

        // --- 4. Verify signature ---
        boolean isValid = hmacSignatureService.verifySignature(body, timestamp, receivedSignature);

        if (!isValid) {
            log.warn("Invalid HMAC signature for: {} | method: {}", request.getRequestURI(), request.getMethod());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid request signature");
            return;
        }

        log.debug("HMAC signature verified successfully for: {}", request.getRequestURI());
        filterChain.doFilter(cachedRequest, response);
    }
}
