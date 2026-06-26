package com.example.tmp.controller;

import com.example.tmp.payload.request.LoginRequest;
import com.example.tmp.payload.response.LoginResponse;
import com.example.tmp.service.AuthService;
import com.example.tmp.util.ApiResponse;
import com.example.tmp.util.ResponseHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.tmp.util.RestEndPoint.AUTH_BASE;
import static com.example.tmp.util.RestEndPoint.LOGIN;
import static com.example.tmp.util.RestEndPoint.LOGOUT;


@RestController
@RequiredArgsConstructor
@RequestMapping(path = AUTH_BASE)
public class AuthController {
    private final AuthService authService;

    @PostMapping(LOGIN)
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(ResponseHandler.successResponse(authService.login(request)));
    }

    @PostMapping(LOGOUT)
    public ResponseEntity<ApiResponse<Void>> logout() {
        authService.logout();
        return ResponseEntity.ok(ResponseHandler.successResponse("Logged out successfully"));
    }
}
