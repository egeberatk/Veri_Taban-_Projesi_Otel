package com.otel.backend.controller;

import com.otel.backend.service.OdaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/odalar")
public class OdaController {
    private final OdaService service;

    public OdaController(OdaService service) {
        this.service = service;
    }

    @GetMapping
    public List<OdaService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public OdaService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OdaService.Cevap ekle(@Valid @RequestBody OdaService.Istek istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public OdaService.Cevap guncelle(@PathVariable Integer id,
            @Valid @RequestBody OdaService.Istek istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable Integer id) {
        service.sil(id);
    }
}
