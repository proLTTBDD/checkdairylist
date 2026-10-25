package com.dailyflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Xu ly loi toan cuc - toan bo API tra loi theo dinh dang chung.
 * Giup Android de hien thi thong bao loi.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Loi validation du lieu dau vao (400)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        return ResponseEntity.badRequest().body(errorResponse(
            HttpStatus.BAD_REQUEST.value(), "Du lieu khong hop le", errors
        ));
    }

    // Tai nguyen khong tim thay (404)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(
            HttpStatus.NOT_FOUND.value(), ex.getMessage(), null
        ));
    }

    // Truy cap bi tu choi (403)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse(
            HttpStatus.FORBIDDEN.value(), ex.getMessage(), null
        ));
    }

    // Loi tong quat (500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(), "Loi he thong, vui long thu lai", null
        ));
    }

    private Map<String, Object> errorResponse(int status, String message, Object details) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status);
        body.put("message", message);
        body.put("timestamp", LocalDateTime.now().toString());
        if (details != null) body.put("errors", details);
        return body;
    }
}
