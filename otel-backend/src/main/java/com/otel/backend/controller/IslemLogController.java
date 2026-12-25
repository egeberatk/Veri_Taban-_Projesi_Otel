package com.otel.backend.controller;

import com.otel.backend.service.IslemLogService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/islem-loglari")
public class IslemLogController {
    private final IslemLogService service;

    public IslemLogController(IslemLogService service) {
        this.service = service;
    }

    @GetMapping
    public List<IslemLogService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public IslemLogService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }
}
