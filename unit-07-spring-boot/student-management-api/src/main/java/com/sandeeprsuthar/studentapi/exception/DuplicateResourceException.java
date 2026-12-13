package com.sandeeprsuthar.studentapi.exception;

/**
 * Thrown when a unique value (roll number, email) already exists -> HTTP 409 Conflict.
 * Author: sandeeprsuthar
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
