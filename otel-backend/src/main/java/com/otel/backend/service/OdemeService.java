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
public class OdemeService {
    private final OdemeRepository repository;

    public OdemeService(OdemeRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer odemeId,
            Integer rezervasyonId,
            BigDecimal tutar,
            LocalDateTime odemeTarihi,
            String odemeYontemi,
            String durum) {}

    private Cevap cevap(Odeme e) {
        return new Cevap(
                e.getOdemeId(),
                e.getRezervasyon() == null ? null : e.getRezervasyon().getRezervasyonId(),
                e.getTutar(),
                e.getOdemeTarihi(),
                e.getOdemeYontemi(),
                e.getDurum());
    }

    private Odeme bul(Integer id) {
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
