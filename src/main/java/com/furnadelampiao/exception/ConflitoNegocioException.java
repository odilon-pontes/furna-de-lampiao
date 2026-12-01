package com.furnadelampiao.exception;

public class ConflitoNegocioException extends RuntimeException {

    public ConflitoNegocioException(String message) {
        super(message);
    }

    public ConflitoNegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}
