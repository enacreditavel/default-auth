package com.enalab.default_auth.auth.infrastructure.exception;

public class ProfileByIdNotFoundException extends RuntimeException {
    public ProfileByIdNotFoundException(String id) {
        super("Profile with ID " + id + " not found");
    }
}
