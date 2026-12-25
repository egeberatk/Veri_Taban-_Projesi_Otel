package com.otel.backend.controller;

import com.otel.backend.service.OdemeService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/odemeler")
public class OdemeController {
    private final OdemeService service;

    public OdemeController(OdemeService service) {
        this.service = service;
    }

    @GetMapping
    public List<OdemeService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public OdemeService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OdemeService.Cevap ekle(@Valid @RequestBody OdemeService.Istek istek) {
        return service.ekle(istek);
    }
}
