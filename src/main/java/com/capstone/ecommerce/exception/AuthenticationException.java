package com.capstone.ecommerce.exception;

public class AuthenticationException extends RuntimeException {
    public ResourceNotFoundException toResourceNotFound() {
        return new ResourceNotFoundException(getMessage());
    }

    public AuthenticationException(String message) {
        super(message);
    }
}
