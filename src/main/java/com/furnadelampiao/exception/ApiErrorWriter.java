package com.furnadelampiao.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Escreve um {@link ApiError} como JSON direto na resposta, para uso fora do
 * MVC (filtros, AuthenticationEntryPoint, AccessDeniedHandler do Spring Security).
 *
 * <pre>
 * apiErrorWriter.write(request, response, HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
 * apiErrorWriter.write(request, response, HttpStatus.FORBIDDEN, "Acesso negado.");
 * </pre>
 */
@Component
public class ApiErrorWriter {

    private final ObjectMapper objectMapper;

    public ApiErrorWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void write(HttpServletRequest request, HttpServletResponse response,
                      HttpStatus status, String message) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        ApiError body = ApiError.of(status.value(), message, request.getRequestURI());
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), body);
    }
}
