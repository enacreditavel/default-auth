package com.enalab.default_auth.auth.infrastructure.api.dto;

import com.enalab.default_auth.auth.application.user.output.UserOutput;

import java.util.UUID;

public record UserResponse(UUID id, String username) {
    public static UserResponse from(UserOutput output){
        return new UserResponse(output.id(), output.username());
    }
}
