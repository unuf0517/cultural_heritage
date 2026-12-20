package com.culturalheritage.exception;

import org.springframework.http.HttpStatus;

/** 登录及会话校验失败。 */
public class AuthException extends RuntimeException {
    private final HttpStatus status;

    public AuthException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
