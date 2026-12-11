package com.workflowhub.backend.common.response;

import java.time.LocalDateTime;
import java.util.Map;

public class ApiErrorResponse {

    private boolean success;
    private String code;
    private String message;
    private Map<String, String> fieldErrors;
    private LocalDateTime timestamp;

    public ApiErrorResponse(
            String code,
            String message,
            Map<String, String> fieldErrors) {

        this.success = false;
        this.code = code;
        this.message = message;
        this.fieldErrors = fieldErrors;
        this.timestamp = LocalDateTime.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}