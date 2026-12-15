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
public class KonaklamaHizmetiService {
    private final KonaklamaHizmetiRepository repository;

    public KonaklamaHizmetiService(KonaklamaHizmetiRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer kullanimId,
            Integer konaklamaId,
            Integer hizmetId,
            Integer adet,
            LocalDateTime kullanimTarihi,
            BigDecimal birimFiyat) {}

    private Cevap cevap(KonaklamaHizmeti e) {
        return new Cevap(
                e.getKullanimId(),
                e.getKonaklama() == null ? null : e.getKonaklama().getKonaklamaId(),
                e.getHizmet() == null ? null : e.getHizmet().getHizmetId(),
                e.getAdet(),
                e.getKullanimTarihi(),
                e.getBirimFiyat());
    }

    private KonaklamaHizmeti bul(Integer id) {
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
