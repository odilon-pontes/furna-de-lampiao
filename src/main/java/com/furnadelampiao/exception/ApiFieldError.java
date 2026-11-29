package com.furnadelampiao.exception;

/** Erro associado a um campo (ou objeto) da requisição. */
public record ApiFieldError(String field, String message) {
}
