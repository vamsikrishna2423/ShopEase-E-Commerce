package com.shopease.exception;

public class ResourceNotFoundException extends java.lang.RuntimeException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}