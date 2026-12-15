package com.otel.backend.controller;

import com.otel.backend.service.RezervasyonService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/rezervasyonlar")
public class RezervasyonController {
    private final RezervasyonService service;

    public RezervasyonController(RezervasyonService service) {
        this.service = service;
    }

    @GetMapping
    public List<RezervasyonService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public RezervasyonService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }
}
