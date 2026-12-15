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
public class MisafirService {
    private final MisafirRepository repository;

    public MisafirService(MisafirRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer misafirId,
            String ad,
            String soyad,
            String telefon,
            String email,
            Integer kullaniciId) {}

    private Cevap cevap(Misafir e) {
        return new Cevap(
                e.getMisafirId(),
                e.getAd(),
                e.getSoyad(),
                e.getTelefon(),
                e.getEmail(),
                e.getKullanici() == null ? null : e.getKullanici().getKullaniciId());
    }

    private Misafir bul(Integer id) {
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
