package com.client.api.exception;

public class DolarApiException extends RuntimeException {

    public DolarApiException(String message) {
        super(message);
    }

    public DolarApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
