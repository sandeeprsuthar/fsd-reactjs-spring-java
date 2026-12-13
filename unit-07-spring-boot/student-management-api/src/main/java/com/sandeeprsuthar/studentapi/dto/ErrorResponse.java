package com.sandeeprsuthar.studentapi.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The single JSON error format used by every endpoint (built in GlobalExceptionHandler).
 * Author: sandeeprsuthar
 */
public record ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path,
                            Map<String, String> fieldErrors) {
}
