package org.example.usermanagement.controller.exceptionhandlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice   // used for catching exceptions and errors and return clean HTTP status codes like 400, 404, 409 ...
public class RestExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        Map<String, Object> map = new HashMap<>();
        map.put("timestamp", LocalDateTime.now());
        map.put("status", HttpStatus.NOT_FOUND.value());
        map.put("error", "Not found !");
        map.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateResourceException ex) {
        Map<String, Object> map = new HashMap<>();
        map.put("timestamp", LocalDateTime.now());
        map.put("status", HttpStatus.CONFLICT.value());
        map.put("error", "Duplicate resource !");
        map.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(map);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> mapErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            mapErrors.put(error.getField(), error.getDefaultMessage());   // extract the errors to put in the final map as response
        }

        Map<String, Object> mapFinal = new HashMap<>();
        mapFinal.put("timestamp", LocalDateTime.now());
        mapFinal.put("status", HttpStatus.BAD_REQUEST.value());
        mapFinal.put("error", "Validation Error");
        mapFinal.put("errors", mapErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapFinal);

    }
}
