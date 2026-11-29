package com.furnadelampiao.exception;

/** Violação de regra de negócio. Resulta em HTTP 400 Bad Request. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String message) {
        super(message);
    }

    public RegraNegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}
