package com.sandeeprsuthar.eventhub.exception;

import org.springframework.http.HttpStatus;

/**
 * Business error with the HTTP status it should produce (404 not found, 409 conflict ...).
 * Author: sandeeprsuthar
 */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
