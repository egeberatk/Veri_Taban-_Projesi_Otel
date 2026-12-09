package com.otel.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.ArrayList;

import com.otel.backend.model.Oda;

@RestController
public class OdaController {

    private final List<Oda> odalar = new ArrayList<>();

    public OdaController() {
        Oda o1 = new Oda(1, "101", "Cift Kisilik", 1500.0, true);
        Oda o2 = new Oda(2, "102", "Tek Kisilik", 1000.0, false);
        Oda o3 = new Oda(3, "103", "Suit", 3000.0, true);

        odalar.add(o1);
        odalar.add(o2);
        odalar.add(o3);
    }

    @GetMapping("/api/oda")
    public Oda oda() {
        return odalar.get(0);
    }

    @GetMapping("/api/odalar")
    public List<Oda> odalariGetir() {
        return odalar;
    }

    @GetMapping("/api/odalar/{id}")
    public Oda odaGetir(@PathVariable int id) {
        for (Oda o : odalar) {
            if (o.getOdaId() == id) {
                return o;
            }
        }
        return null;
    }
}