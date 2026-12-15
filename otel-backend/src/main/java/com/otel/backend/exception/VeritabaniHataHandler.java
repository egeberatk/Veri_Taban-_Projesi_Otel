package com.otel.backend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class VeritabaniHataHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> veriKurali() {
        return Map.of("mesaj", "Veritabani kisitlamasi nedeniyle islem tamamlanamadi");
    }
}
