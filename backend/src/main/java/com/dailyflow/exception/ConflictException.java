package com.dailyflow.exception;

/** Du lieu bi trung (vi du email da ton tai) -> 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
