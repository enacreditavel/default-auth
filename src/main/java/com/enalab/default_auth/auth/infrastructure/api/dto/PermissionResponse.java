package com.enalab.default_auth.auth.infrastructure.api.dto;

import com.enalab.default_auth.auth.application.permission.output.PermissionOutput;

import java.util.UUID;

public record PermissionResponse(UUID id, String name) {
    public static PermissionResponse from(PermissionOutput output) {
        return new PermissionResponse(output.id(), output.name());
    }
}
