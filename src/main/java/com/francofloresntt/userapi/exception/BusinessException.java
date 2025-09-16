package com.francofloresntt.userapi.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final int statusCode;

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.statusCode = status.value();
    }

    public int getStatusCode() {
        return statusCode;
    }
}
