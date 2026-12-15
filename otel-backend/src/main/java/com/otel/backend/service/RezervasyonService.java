package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class RezervasyonService {
    private final RezervasyonRepository repository;

    public RezervasyonService(RezervasyonRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer rezervasyonId,
            Integer misafirId,
            Integer odaId,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            LocalDateTime rezervasyonTarihi,
            String durum) {}

    private Cevap cevap(Rezervasyon e) {
        return new Cevap(
                e.getRezervasyonId(),
                e.getMisafir() == null ? null : e.getMisafir().getMisafirId(),
                e.getOda() == null ? null : e.getOda().getOdaId(),
                e.getGirisTarihi(),
                e.getCikisTarihi(),
                e.getRezervasyonTarihi(),
                e.getDurum());
    }

    private Rezervasyon bul(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayit bulunamadi"));
    }

    public List<Cevap> tumunuGetir() {
        return repository.findAll().stream().map(this::cevap).toList();
    }

    public Cevap idIleGetir(Integer id) {
        return cevap(bul(id));
    }
}
