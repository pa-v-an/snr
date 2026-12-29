package com.snr.exception;

/** 401 - wrong login */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) { super(message); }
}
