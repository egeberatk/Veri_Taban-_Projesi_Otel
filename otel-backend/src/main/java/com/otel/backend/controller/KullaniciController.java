package com.otel.backend.controller;

import java.security.Principal;

import com.otel.backend.service.KullaniciService;
import org.springframework.web.bind.annotation.*;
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

    @PutMapping("/{id}/yetki")
    public KullaniciService.Cevap yetkiGuncelle(@PathVariable Integer id,
            @Valid @RequestBody KullaniciService.YetkiIstek istek, Principal principal) {
        return service.yetkiGuncelle(id, istek, principal.getName());
    }
}
