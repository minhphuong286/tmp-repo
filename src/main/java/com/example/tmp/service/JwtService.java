package com.example.tmp.service;

import com.example.tmp.dto.Token;
import com.example.tmp.model.CustomUserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    Long extractUserId(String token);

    Boolean isTokenValid(String token, CustomUserDetails customUserDetails);

    UsernamePasswordAuthenticationToken getAuthenticationToken(String token, UserDetails userDetails);

    Token generateToken(Boolean isRefreshToken, CustomUserDetails userDetails);
}
