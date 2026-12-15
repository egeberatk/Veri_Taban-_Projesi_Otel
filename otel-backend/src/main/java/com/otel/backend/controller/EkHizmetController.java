package com.otel.backend.controller;

import com.otel.backend.service.EkHizmetService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ek-hizmetler")
public class EkHizmetController {
    private final EkHizmetService service;

    public EkHizmetController(EkHizmetService service) {
        this.service = service;
    }

    @GetMapping
    public List<EkHizmetService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public EkHizmetService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EkHizmetService.Cevap ekle(@Valid @RequestBody EkHizmetService.Istek istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public EkHizmetService.Cevap guncelle(@PathVariable Integer id,
            @Valid @RequestBody EkHizmetService.Istek istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable Integer id) {
        service.sil(id);
    }
}
