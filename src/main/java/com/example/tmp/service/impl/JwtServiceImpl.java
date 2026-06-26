package com.example.tmp.service.impl;

import com.example.tmp.dto.Token;
import com.example.tmp.model.CustomUserDetails;
import com.example.tmp.properties.JWTProperties;
import com.example.tmp.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {
    private final JWTProperties jwtProperties;

    @Override
    public Long extractUserId(String token) {
        return Long.parseLong(extractClaim(token, Claims::getSubject));
    }

    @Override
    public Boolean isTokenValid(String token, CustomUserDetails customUserDetails) {
        try {
            final Long userId = extractUserId(token);
            return (Objects.equals(userId, customUserDetails.getUserId()) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public UsernamePasswordAuthenticationToken getAuthenticationToken(String token, UserDetails userDetails) {
        Claims claims = extractAllClaims(token);

        final Collection<? extends GrantedAuthority> authorities =
                Arrays.stream(claims.get("roles").toString().split(","))
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

        return new UsernamePasswordAuthenticationToken(userDetails, "", authorities);
    }

    @Override
    public Token generateToken(Boolean isRefreshToken, CustomUserDetails userDetails) {
        String authorities = userDetails.getAuthoritiesAsString();
        String accountId = userDetails.getUserId().toString();
        return this.generateToken(isRefreshToken, authorities, accountId);
    }

    private Token generateToken(
            Boolean isRefreshToken,
            String authorities,
            String subject
    ) {
        Date createdOn = new Date(System.currentTimeMillis());
        Integer expiration = isRefreshToken
                ? jwtProperties.getAccessTokenExpiredInMinutes()
                : jwtProperties.getRefreshTokenExpiredInMinutes();

        Date expireOn = new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(expiration));

        String token = Jwts.builder()
                .claim("roles", authorities)
                .setSubject(subject)
                .setIssuedAt(createdOn)
                .setExpiration(expireOn)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
        return new Token(token, createdOn, expireOn);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolvers) {
        final Claims claims = extractAllClaims(token);
        return claimsResolvers.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token)
                .getBody();
    }

    public Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecretKey());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
