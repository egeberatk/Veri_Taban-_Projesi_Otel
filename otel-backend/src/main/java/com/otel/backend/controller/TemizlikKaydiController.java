package com.otel.backend.controller;

import com.otel.backend.service.TemizlikKaydiService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/temizlik-kayitlari")
public class TemizlikKaydiController {
    private final TemizlikKaydiService service;

    public TemizlikKaydiController(TemizlikKaydiService service) {
        this.service = service;
    }

    @GetMapping
    public List<TemizlikKaydiService.Cevap> tumunuGetir() {
        return service.tumunuGetir();
    }

    @GetMapping("/{id}")
    public TemizlikKaydiService.Cevap idIleGetir(@PathVariable Integer id) {
        return service.idIleGetir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TemizlikKaydiService.Cevap baslat(@Valid @RequestBody TemizlikKaydiService.Istek istek) {
        return service.baslat(istek);
    }

    @PutMapping("/{id}/tamamla")
    public TemizlikKaydiService.Cevap tamamla(@PathVariable Integer id) {
        return service.tamamla(id);
    }
}
