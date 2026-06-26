package com.example.tmp.payload.request;

import com.example.tmp.enums.Role;

public record UserCreationRequest(
        String username,

        String password,

        Role role
){

}
