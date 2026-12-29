package com.snr.exception;

/** 400 - the request is wrong */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
