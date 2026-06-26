package com.example.tmp.util;

import org.springframework.stereotype.Component;

@Component
public class ResponseHandler {
    public static <T> ApiResponse<T> successResponse(final T data) {
        ApiResponse<T> response = new ApiResponse();
        response.setSuccess(Boolean.TRUE);
        response.setData(data);
        return response;
    }

    public static <T> ApiResponse<T> successResponse(final String message) {
        ApiResponse<T> response = new ApiResponse();
        response.setSuccess(Boolean.TRUE);
        response.setMessage(message);
        return response;
    }

    public static <T> ApiResponse<T> errorResponse(String message, Integer messageCode) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(Boolean.FALSE);
        response.setMessageCode(messageCode);
        response.setMessage(message);
        return response;
    }
}
