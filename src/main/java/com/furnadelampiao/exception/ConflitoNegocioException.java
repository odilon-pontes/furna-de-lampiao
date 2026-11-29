package com.furnadelampiao.exception;

/** Conflito com o estado atual dos dados (ex.: duplicidade). Resulta em HTTP 409 Conflict. */
public class ConflitoNegocioException extends RuntimeException {

    public ConflitoNegocioException(String message) {
        super(message);
    }

    public ConflitoNegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}
