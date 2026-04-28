package br.com.nt_consult.book_api.api.exception;

import br.com.nt_consult.book_api.api.dto.error.ErrorResponse;
import br.com.nt_consult.book_api.api.dto.error.FieldErrorDTO;
import br.com.nt_consult.book_api.domain.exception.DataNotFoundException;
import br.com.nt_consult.book_api.domain.exception.ValidationException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<FieldErrorDTO> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> FieldErrorDTO.builder()
                        .field(err.getField())
                        .message(err.getDefaultMessage())
                        .build())
                .toList();

        ErrorResponse response = ErrorResponse.builder()
                .message("Erro de validação nos campos")
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .status(BAD_REQUEST.value())
                .error(BAD_REQUEST.name())
                .fieldErrors(fieldErrors)
                .build();

        log.warn("[ExceptionHandler] Erro de validação: {}", fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {

        List<FieldErrorDTO> fieldErrors = ex.getConstraintViolations()
                .stream()
                .map(err -> FieldErrorDTO.builder()
                        .field(err.getPropertyPath().toString())
                        .message(err.getMessage())
                        .build())
                .toList();

        ErrorResponse response = ErrorResponse.builder()
                .message("Violação de restrições")
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .status(BAD_REQUEST.value())
                .error(BAD_REQUEST.name())
                .fieldErrors(fieldErrors)
                .build();

        log.warn("[ExceptionHandler] ConstraintViolation: {}", fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EntityNotFoundException ex, HttpServletRequest request) {

        ErrorResponse response = buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );

        log.warn("[ExceptionHandler] Recurso não encontrado: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {

        ErrorResponse response = buildError(
                BAD_REQUEST,
                ex.getMessage(),
                request.getRequestURI()
        );

        log.warn("[ExceptionHandler] Argumento inválido: {}", ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, HttpServletRequest request) {

        ErrorResponse response = buildError(
                INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                request.getRequestURI()
        );

        log.error("[ExceptionHandler] Erro de validação {}", ex.getMessage(), ex);

        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDataNotFoundException(DataNotFoundException ex, HttpServletRequest request) {

        ErrorResponse response = buildError(
                NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );

        log.error("[ExceptionHandler] {}", ex.getMessage(), ex);

        return ResponseEntity.status(NOT_FOUND).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {

        ErrorResponse response = buildError(
                INTERNAL_SERVER_ERROR,
                "Erro interno inesperado",
                request.getRequestURI()
        );

        log.error("[ExceptionHandler] Erro inesperado", ex);

        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(response);
    }

    private ErrorResponse buildError(HttpStatus status, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.name())
                .message(message)
                .path(path)
                .build();
    }

}