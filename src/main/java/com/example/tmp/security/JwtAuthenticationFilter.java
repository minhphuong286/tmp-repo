package com.example.tmp.security;

import com.example.tmp.service.TokenBlacklistService;
import org.apache.commons.lang3.StringUtils;
import com.example.tmp.model.CustomUserDetails;
import com.example.tmp.service.JwtService;
import com.example.tmp.service.UserAuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserAuthService userAuthService;
    private final TokenBlacklistService tokenBlacklistService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();


    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        String prefixToken = "Bearer ";

        if (StringUtils.isEmpty(authHeader) || !StringUtils.startsWith(authHeader, prefixToken)) {
            filterChain.doFilter(request, response);
            return;
        }
        jwt = authHeader.substring(prefixToken.length());

        // Reject blacklisted tokens immediately
        if (tokenBlacklistService.isBlacklisted(jwt)) {
            filterChain.doFilter(request, response);
            return;
        }

        Long accountId = jwtService.extractUserId(jwt);

        if (accountId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            CustomUserDetails customUserDetails = userAuthService.loadUserByUserId(accountId);
            if (Boolean.TRUE.equals(jwtService.isTokenValid(jwt, customUserDetails))) {
                UsernamePasswordAuthenticationToken authentication = jwtService.getAuthenticationToken(jwt, customUserDetails);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);

                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
                securityContextRepository.saveContext(context, request, response);
            }
        }
        filterChain.doFilter(request, response);
    }

}
