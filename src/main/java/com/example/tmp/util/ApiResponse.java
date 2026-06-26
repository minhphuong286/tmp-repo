package com.example.tmp.util;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiResponse<T> {
    private Boolean success;
    private Integer messageCode;
    private String message;
    private T data;


}
