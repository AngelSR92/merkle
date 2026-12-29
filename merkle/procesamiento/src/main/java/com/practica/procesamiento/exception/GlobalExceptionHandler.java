package com.practica.procesamiento.exception;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CsvInvalidoException.class)
    public ResponseEntity<Map<String, String>> csv(CsvInvalidoException e) {
        return error(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(RecursoNoEncontradoException e) {
        return error(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(PromptNoPendienteException.class)
    public ResponseEntity<Map<String, String>> noPendiente(PromptNoPendienteException e) {
        return error(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(OpenAIException.class)
    public ResponseEntity<Map<String, String>> openai(OpenAIException e) {
        log.warn("{}. Causa: {}", e.getMessage(), String.valueOf(e.getCause()));
        return error(HttpStatus.BAD_GATEWAY, e);
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus estado, RuntimeException e) {
        return ResponseEntity.status(estado).body(Map.of("error", e.getMessage()));
    }
}
