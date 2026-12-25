package com.otel.backend.controller;

import com.otel.backend.service.MisafirService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/misafirler")
public class MisafirController {
    private final MisafirService service;

    public MisafirController(MisafirService service) {
        this.service = service;
    }

    @GetMapping
    public List<MisafirService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public MisafirService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MisafirService.Cevap ekle(@Valid @RequestBody MisafirService.Istek istek) {
        return service.ekle(istek);
    }
}
