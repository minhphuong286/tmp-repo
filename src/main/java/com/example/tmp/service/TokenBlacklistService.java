package com.example.tmp.service;

public interface TokenBlacklistService {
    void blacklist(String token);

    boolean isBlacklisted(String token);
}
