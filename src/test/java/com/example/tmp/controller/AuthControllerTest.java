
package com.example.tmp.controller;

import com.example.tmp.payload.request.LoginRequest;
import com.example.tmp.payload.response.LoginResponse;
import com.example.tmp.service.AuthService;
import com.example.tmp.util.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.tmp.util.RestEndPoint.AUTH_BASE;
import static com.example.tmp.util.RestEndPoint.LOGIN;
import static com.example.tmp.util.RestEndPoint.LOGOUT;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    @DisplayName("POST login - should return 200 and token on valid credentials")
    @WithMockUser
    void login_validCredentials_returnsOkWithToken() throws Exception {
        LoginRequest request = new LoginRequest("testuser","testpassword");

        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken("mocked-jwt-token")
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post(AUTH_BASE + LOGIN)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").value("mocked-jwt-token"));

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("POST logout - should return 200 and success message")
    @WithMockUser
    void logout_authenticatedUser_returnsOk() throws Exception {
        doNothing().when(authService).logout();

        mockMvc.perform(post(AUTH_BASE + LOGOUT)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Logged out successfully"));

        verify(authService, times(1)).logout();
    }

    @Test
    @DisplayName("POST login - should return 403 when no CSRF token provided")
    void login_noCsrf_returnsForbidden() throws Exception {
        LoginRequest request = new LoginRequest("testuser","testpassword");

        mockMvc.perform(post(AUTH_BASE + LOGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
