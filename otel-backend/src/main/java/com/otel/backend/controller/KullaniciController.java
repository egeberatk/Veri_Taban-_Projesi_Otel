package com.otel.backend.controller;

import com.otel.backend.service.KullaniciService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/kullanicilar")
public class KullaniciController {
    private final KullaniciService service;

    public KullaniciController(KullaniciService service) {
        this.service = service;
    }

    @GetMapping
    public List<KullaniciService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public KullaniciService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }
}
