package com.enalab.default_auth.auth.infrastructure.exception;

public class PermissionByNameNotFoundException extends RuntimeException {
    public PermissionByNameNotFoundException(String name) {
        super("Permission with name " + name + " not found");
    }
}
