package com.otel.backend.controller;

import com.otel.backend.service.KonaklamaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/konaklamalar")
public class KonaklamaController {
    private final KonaklamaService service;

    public KonaklamaController(KonaklamaService service) {
        this.service = service;
    }

    @GetMapping
    public List<KonaklamaService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public KonaklamaService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }
}
