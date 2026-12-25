package com.otel.backend.controller;

import com.otel.backend.service.OdaTipiService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/oda-tipleri")
public class OdaTipiController {
    private final OdaTipiService service;

    public OdaTipiController(OdaTipiService service) {
        this.service = service;
    }

    @GetMapping
    public List<OdaTipiService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public OdaTipiService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OdaTipiService.Cevap ekle(@Valid @RequestBody OdaTipiService.Istek istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public OdaTipiService.Cevap guncelle(@PathVariable Integer id,
            @Valid @RequestBody OdaTipiService.Istek istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable Integer id) {
        service.sil(id);
    }
}
