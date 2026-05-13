package com.enalab.default_auth.auth.infrastructure.exception;

public class FiguringItOutException extends RuntimeException {
    public FiguringItOutException(String message) {
        super("That's the problem: " + message);
    }
}
