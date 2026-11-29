package com.furnadelampiao.exception;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Excecoes do Spring Security que NAO podem ser tratadas aqui: precisam chegar ao
     * ExceptionTranslationFilter (401/403). Comparadas por nome para nao exigir a
     * dependencia do Spring Security neste momento.
     */
    private static final Set<String> SECURITY_EXCEPTIONS = Set.of(
            "org.springframework.security.access.AccessDeniedException",
            "org.springframework.security.core.AuthenticationException");

    // ---------- Excecoes de negocio ----------

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleNaoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, List.of());
    }

    @ExceptionHandler(ConflitoNegocioException.class)
    public ResponseEntity<ApiError> handleConflito(ConflitoNegocioException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), req, List.of());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ApiError> handleRegraNegocio(RegraNegocioException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req, List.of());
    }

    // ---------- Validacao / leitura da requisicao ----------

    /** Cobre MethodArgumentNotValidException (que estende BindException). */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiError> handleBind(BindException ex, HttpServletRequest req) {
        List<ApiFieldError> errors = new ArrayList<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.add(new ApiFieldError(fe.getField(), fe.getDefaultMessage()));
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(ge -> errors.add(new ApiFieldError(ge.getObjectName(), ge.getDefaultMessage())));
        return build(HttpStatus.BAD_REQUEST, "Dados da requisição inválidos.", req, errors);
    }

    /** Validacao de parametros de metodo (@RequestParam/@PathVariable com constraints), Spring 6.1+. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> handleMethodValidation(HandlerMethodValidationException ex, HttpServletRequest req) {
        List<ApiFieldError> errors = new ArrayList<>();
        ex.getParameterValidationResults().forEach(r -> {
            String nome = r.getMethodParameter().getParameterName();
            r.getResolvableErrors().forEach(e ->
                    errors.add(new ApiFieldError(nome != null ? nome : "parametro", e.getDefaultMessage())));
        });
        return build(HttpStatus.BAD_REQUEST, "Dados da requisição inválidos.", req, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        List<ApiFieldError> errors = new ArrayList<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            errors.add(new ApiFieldError(ultimoNo(v.getPropertyPath().toString()), v.getMessage()));
        }
        return build(HttpStatus.BAD_REQUEST, "Dados da requisição inválidos.", req, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        List<ApiFieldError> errors = List.of();
        if (ex.getCause() instanceof MismatchedInputException mie && !mie.getPath().isEmpty()) {
            String campo = mie.getPath().stream()
                    .map(ref -> ref.getFieldName() != null ? ref.getFieldName() : "[" + ref.getIndex() + "]")
                    .reduce((a, b) -> a + "." + b).orElse("");
            errors = List.of(new ApiFieldError(campo, "Valor inválido ou de tipo incorreto."));
        }
        return build(HttpStatus.BAD_REQUEST, "Corpo da requisição ilegível ou malformado.", req, errors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String esperado = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "desconhecido";
        String msg = "Parâmetro '" + ex.getName() + "' com valor inválido (esperado: " + esperado + ").";
        return build(HttpStatus.BAD_REQUEST, msg, req, List.of(new ApiFieldError(ex.getName(), msg)));
    }

    // ---------- Persistencia / upload ----------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violação de integridade em {}: {}", req.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "A operação viola uma restrição de integridade dos dados.", req, List.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleMaxUpload(MaxUploadSizeExceededException ex, HttpServletRequest req) {
        return build(HttpStatus.PAYLOAD_TOO_LARGE, "O arquivo enviado excede o tamanho máximo permitido.", req, List.of());
    }

    // ---------- Erros padrao do Spring MVC (405, 415, 404 de rota, etc.) ----------

    @ExceptionHandler({
            HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class,
            HttpMediaTypeNotAcceptableException.class,
            MissingServletRequestParameterException.class,
            NoResourceFoundException.class,
            ErrorResponseException.class })
    public ResponseEntity<ApiError> handleSpringMvc(Exception ex, HttpServletRequest req) {
        ErrorResponse er = (ErrorResponse) ex;
        HttpStatusCode status = er.getStatusCode();
        String msg = er.getBody().getDetail() != null ? er.getBody().getDetail() : "Erro na requisição.";
        HttpHeaders headers = er.getHeaders();
        return ResponseEntity.status(status).headers(headers)
                .body(ApiError.of(status.value(), msg, req.getRequestURI()));
    }

    // ---------- Fallback ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) throws Exception {
        if (isSecurityException(ex)) {
            // Repropaga para o ExceptionTranslationFilter responder 401/403.
            throw ex;
        }
        log.error("Erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor.", req, List.of());
    }

    // ---------- helpers ----------

    private static boolean isSecurityException(Throwable ex) {
        for (Throwable t = ex; t != null; t = (t.getCause() == t ? null : t.getCause())) {
            for (Class<?> c = t.getClass(); c != null; c = c.getSuperclass()) {
                if (SECURITY_EXCEPTIONS.contains(c.getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String ultimoNo(String path) {
        int i = path.lastIndexOf('.');
        return i >= 0 ? path.substring(i + 1) : path;
    }

    private static ResponseEntity<ApiError> build(HttpStatus status, String message,
                                                   HttpServletRequest req, List<ApiFieldError> fieldErrors) {
        return ResponseEntity.status(status)
                .body(ApiError.of(status.value(), message, req.getRequestURI(), fieldErrors));
    }
}
