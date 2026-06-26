package com.example.tmp.service.impl;

import com.example.tmp.dto.Token;
import com.example.tmp.model.CustomUserDetails;
import com.example.tmp.payload.request.LoginRequest;
import com.example.tmp.payload.response.LoginResponse;
import com.example.tmp.service.AuthService;
import com.example.tmp.service.JwtService;
import com.example.tmp.service.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;


    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        if (authentication == null) {
            throw new AuthenticationServiceException("Authentication failed");
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Token accessToken = jwtService.generateToken(false, userDetails);
        Token refreshToken = jwtService.generateToken(true, userDetails);
        return new LoginResponse(
                accessToken.token(),
                accessToken.expireAt().toInstant().atZone(ZoneOffset.UTC).toLocalDateTime(),
                refreshToken.token(),
                refreshToken.expireAt().toInstant().atZone(ZoneOffset.UTC).toLocalDateTime()
        );
    }

    @Override
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String token) {
            tokenBlacklistService.blacklist(token);
            log.info("Token blacklisted for user: {}", authentication.getName());
        }
        SecurityContextHolder.clearContext();
    }

}
