package com.enalab.default_auth.auth.infrastructure.exception;

public class UserByIdNotFoundException extends RuntimeException {
    public UserByIdNotFoundException(String username) {
        super("No users founded with the ID: " + username);
    }
}
