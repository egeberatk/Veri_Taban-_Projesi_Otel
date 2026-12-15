package com.otel.backend.controller;

import com.otel.backend.service.PersonelService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/personeller")
public class PersonelController {
    private final PersonelService service;

    public PersonelController(PersonelService service) {
        this.service = service;
    }

    @GetMapping
    public List<PersonelService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public PersonelService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonelService.Cevap ekle(@Valid @RequestBody PersonelService.Istek istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public PersonelService.Cevap guncelle(@PathVariable Integer id,
            @Valid @RequestBody PersonelService.Istek istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable Integer id) {
        service.sil(id);
    }
}
