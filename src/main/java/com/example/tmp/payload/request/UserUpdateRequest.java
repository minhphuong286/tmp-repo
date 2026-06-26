package com.example.tmp.payload.request;

import com.example.tmp.enums.Role;

public record UserUpdateRequest(
        String username,

        Role role
){

}
