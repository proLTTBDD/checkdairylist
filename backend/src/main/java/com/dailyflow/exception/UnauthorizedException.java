package com.dailyflow.exception;

/** Sai thong tin dang nhap -> 401. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
