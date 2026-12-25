package com.otel.backend.controller;

import com.otel.backend.service.KonaklamaHizmetiService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/konaklama-hizmetleri")
public class KonaklamaHizmetiController {
    private final KonaklamaHizmetiService service;

    public KonaklamaHizmetiController(KonaklamaHizmetiService service) {
        this.service = service;
    }

    @GetMapping
    public List<KonaklamaHizmetiService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public KonaklamaHizmetiService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KonaklamaHizmetiService.Cevap ekle(@Valid @RequestBody KonaklamaHizmetiService.Istek istek) {
        return service.ekle(istek);
    }
}
