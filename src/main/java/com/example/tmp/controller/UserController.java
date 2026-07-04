package com.example.tmp.controller;

import com.example.tmp.payload.request.UserCreationRequest;
import com.example.tmp.payload.request.UserUpdateRequest;
import com.example.tmp.payload.response.UserResponse;
import com.example.tmp.service.UserService;
import com.example.tmp.util.ApiResponse;
import com.example.tmp.util.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.example.tmp.util.RestEndPoint.AVATAR;
import static com.example.tmp.util.RestEndPoint.USER_BASE;
import static com.example.tmp.util.RestEndPoint.USER_BY_ID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = USER_BASE)
public class UserController {
    private final UserService userService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping()
    public ResponseEntity<ApiResponse<List<?>>> getUsers() {
        var response = userService.getAllUsers();
        return ResponseEntity.ok(ResponseHandler.successResponse(response));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping(USER_BY_ID)
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseHandler.successResponse(userService.getUserById(id)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping()
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@RequestBody UserCreationRequest request) {
        var response = userService.createUser(request);
        return ResponseEntity.ok(ResponseHandler.successResponse(response));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping(USER_BY_ID)
    public ResponseEntity<ApiResponse<Void>> updateUser(
            @PathVariable Long id, @RequestBody UserUpdateRequest request
    ) {
        userService.updateUserById(id, request);
        return ResponseEntity.ok(ResponseHandler.successResponse("User updated successfully"));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Update user avatar", description = "Upload a new avatar image for the user")
    @PutMapping(USER_BY_ID + AVATAR)
    public ResponseEntity<Void> updateUserAvatar(
            @PathVariable(name = "id") Long userId,
            @RequestParam MultipartFile file
    ) {
        userService.updateUserAvatar(userId, file);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping(USER_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok(ResponseHandler.successResponse("User deleted successfully"));
    }
}
