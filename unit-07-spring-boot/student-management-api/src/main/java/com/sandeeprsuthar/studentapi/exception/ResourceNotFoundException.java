package com.sandeeprsuthar.studentapi.exception;

/**
 * Thrown when an id / roll number / department does not exist -> HTTP 404.
 * Author: sandeeprsuthar
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
