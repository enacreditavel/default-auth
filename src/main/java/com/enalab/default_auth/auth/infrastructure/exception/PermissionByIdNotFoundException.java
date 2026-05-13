package com.enalab.default_auth.auth.infrastructure.exception;

public class PermissionByIdNotFoundException extends RuntimeException {
    public PermissionByIdNotFoundException(String name) {
        super("Permission with ID " + name + " not found");
    }
}
