package com.enalab.default_auth.auth.infrastructure.exception.handler;

import com.enalab.default_auth.auth.infrastructure.exception.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(UserByUsernameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUserByUsernameNotFoundException(UserByUsernameNotFoundException ex){
        return ex.getMessage();
    }
    @ExceptionHandler(UserByIdNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUserByIdNotFoundException(UserByIdNotFoundException ex){
        return ex.getMessage();
    }

    @ExceptionHandler(PermissionByNameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handlePermissionByNameNotFoundException(PermissionByNameNotFoundException ex){
        return ex.getMessage();
    }

    @ExceptionHandler(PermissionByIdNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handlePermissionByIdNotFoundException(PermissionByIdNotFoundException ex){
        return ex.getMessage();
    }

    @ExceptionHandler(ProfileByNameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleProfileByNameNotFoundException(ProfileByNameNotFoundException ex){
        return ex.getMessage();
    }

    @ExceptionHandler(ProfileByIdNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleProfileByIdNotFoundException(ProfileByIdNotFoundException ex){
        return ex.getMessage();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleConflict(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Erro: " + e.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public String figuringItOut(AuthenticationException ex) {
        return ex.getMessage();
    }
}
