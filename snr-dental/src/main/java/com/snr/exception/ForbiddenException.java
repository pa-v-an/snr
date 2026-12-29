package com.snr.exception;

/** 403 - you are not allowed */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}
