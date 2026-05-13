package com.enalab.default_auth.auth.infrastructure.exception;

public class ProfileByNameNotFoundException extends RuntimeException {
    public ProfileByNameNotFoundException(String name) {
        super("Profile with name " + name + " not found");
    }
}
