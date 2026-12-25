package com.otel.backend.controller;

import com.otel.backend.service.KonaklamaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
import java.security.Principal;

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

    @GetMapping("/benim")
    public List<KonaklamaService.GecmisCevap> benimGecmisKonaklamalarim(Principal principal) {
        return service.benimGecmisKonaklamalarim(principal.getName());
    }

    @GetMapping("/{id}")
    public KonaklamaService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public KonaklamaService.Cevap checkIn(@Valid @RequestBody KonaklamaService.CheckInIstek istek) {
        return service.checkIn(istek);
    }

    @PostMapping("/{id}/check-out")
    public KonaklamaService.CheckOutCevap checkOut(@PathVariable Integer id,
            @Valid @RequestBody KonaklamaService.CheckOutIstek istek) {
        return service.checkOut(id, istek);
    }
}
