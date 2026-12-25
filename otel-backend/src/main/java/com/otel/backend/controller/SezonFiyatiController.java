package com.otel.backend.controller;

import com.otel.backend.service.SezonFiyatiService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/sezon-fiyatlari")
public class SezonFiyatiController {
    private final SezonFiyatiService service;

    public SezonFiyatiController(SezonFiyatiService service) {
        this.service = service;
    }

    @GetMapping
    public List<SezonFiyatiService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public SezonFiyatiService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SezonFiyatiService.Cevap ekle(@Valid @RequestBody SezonFiyatiService.Istek istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public SezonFiyatiService.Cevap guncelle(@PathVariable Integer id,
            @Valid @RequestBody SezonFiyatiService.Istek istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable Integer id) {
        service.sil(id);
    }
}
