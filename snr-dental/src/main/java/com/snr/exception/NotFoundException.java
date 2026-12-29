package com.snr.exception;

/** 404 - something does not exist */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
