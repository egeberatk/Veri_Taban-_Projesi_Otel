package com.otel.backend.controller;

import java.security.Principal;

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RezervasyonService.Cevap ekle(@Valid @RequestBody RezervasyonService.Istek istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}/onayla")
    public RezervasyonService.Cevap onayla(@PathVariable Integer id) {
        return service.onayla(id);
    }

    @PutMapping("/{id}/iptal")
    public RezervasyonService.Cevap iptalEt(@PathVariable Integer id) {
        return service.iptalEt(id);
    }

    @GetMapping("/{id}/tutar")
    public RezervasyonService.TutarCevap tutarGetir(@PathVariable Integer id) {
        return service.tutarGetir(id);
    }

    @GetMapping("/benim")
    public List<RezervasyonService.Cevap> benimRezervasyonlarim(Principal principal) {
        return service.benimRezervasyonlarim(principal.getName());
    }

    @PostMapping("/benim")
    @ResponseStatus(HttpStatus.CREATED)
    public RezervasyonService.Cevap benimIcinEkle(
            @Valid @RequestBody RezervasyonService.MisafirIstek istek, Principal principal) {
        return service.benimIcinEkle(istek, principal.getName());
    }

    @GetMapping("/benim/{id}")
    public RezervasyonService.Cevap benimRezervasyonum(@PathVariable Integer id, Principal principal) {
        return service.benimRezervasyonum(id, principal.getName());
    }

    @PutMapping("/benim/{id}/iptal")
    public RezervasyonService.Cevap benimkiniIptalEt(@PathVariable Integer id, Principal principal) {
        return service.benimkiniIptalEt(id, principal.getName());
    }

    @GetMapping("/benim/{id}/tutar")
    public RezervasyonService.TutarCevap benimTutarim(@PathVariable Integer id, Principal principal) {
        return service.benimTutarim(id, principal.getName());
    }
}
