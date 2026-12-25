package com.otel.backend.controller;

import com.otel.backend.service.RaporService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/raporlar")
public class RaporController {
    private final RaporService service;

    public RaporController(RaporService service) {
        this.service = service;
    }

    @GetMapping("/bugunku-giris-cikis")
    public List<RaporService.GirisCikis> bugunkuGirisCikis() {
        return service.bugunkuGirisCikis();
    }

    @GetMapping("/oda-durumlari")
    public List<RaporService.OdaDurum> odaDurumlari() {
        return service.odaDurumlari();
    }

    @GetMapping("/aylik")
    public RaporService.AylikRapor aylikRapor(@RequestParam Integer yil, @RequestParam Integer ay) {
        return service.aylikRapor(yil, ay);
    }
}
