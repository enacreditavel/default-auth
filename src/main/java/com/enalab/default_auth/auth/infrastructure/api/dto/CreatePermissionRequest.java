package com.enalab.default_auth.auth.infrastructure.api.dto;

import com.enalab.default_auth.auth.application.permission.input.CreatePermissionInput;

public record CreatePermissionRequest(String name) {
    public CreatePermissionInput toInput(){
        return new CreatePermissionInput(name);
    }
}
