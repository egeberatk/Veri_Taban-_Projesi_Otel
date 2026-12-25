package com.otel.backend.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import java.sql.SQLException;
import java.util.Map;

@RestControllerAdvice
public class VeritabaniHataHandler {

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> veriKurali(DataAccessException hata) {
        for (Throwable neden = hata; neden != null; neden = neden.getCause()) {
            if (neden instanceof SQLException sql && "45000".equals(sql.getSQLState())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mesaj", sql.getMessage()));
            }
        }
        if (hata instanceof DataIntegrityViolationException) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mesaj", "Veritabani kisitlamasi nedeniyle islem tamamlanamadi"));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("mesaj", "Veritabani islemi tamamlanamadi"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> islemHatasi(ResponseStatusException hata) {
        return ResponseEntity.status(hata.getStatusCode())
                .body(Map.of("mesaj", hata.getReason() == null ? "Islem tamamlanamadi" : hata.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> dogrulamaHatasi(MethodArgumentNotValidException hata) {
        var alan = hata.getBindingResult().getFieldError();
        String mesaj = alan == null ? "Gecersiz istek" : alan.getField() + ": " + alan.getDefaultMessage();
        return ResponseEntity.badRequest().body(Map.of("mesaj", mesaj));
    }
}
