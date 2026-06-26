package com.example.tmp.service;

import com.example.tmp.payload.request.LoginRequest;
import com.example.tmp.payload.response.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    void logout();
}
