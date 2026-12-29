package com.snr.exception;

/** 429 - too many attempts */
public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(String message) { super(message); }
}
