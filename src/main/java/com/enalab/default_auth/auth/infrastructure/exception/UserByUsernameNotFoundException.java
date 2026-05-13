package com.enalab.default_auth.auth.infrastructure.exception;

public class UserByUsernameNotFoundException extends RuntimeException {
    public UserByUsernameNotFoundException(String username) {
        super("No users founded with the usarname: " + username);
    }
}
