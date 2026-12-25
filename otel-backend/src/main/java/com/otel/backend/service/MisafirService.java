package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.util.List;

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

    public record Istek(@NotBlank @Size(max = 45) String ad,
            @NotBlank @Size(max = 45) String soyad, @Size(max = 20) String telefon,
            @Email @Size(max = 100) String email) {}

    @Transactional
    public Cevap ekle(Istek istek) {
        Misafir e = new Misafir();
        e.setAd(istek.ad());
        e.setSoyad(istek.soyad());
        e.setTelefon(istek.telefon());
        e.setEmail(istek.email() == null || istek.email().isBlank() ? null
                : istek.email().trim().toLowerCase(java.util.Locale.ROOT));
        return cevap(repository.saveAndFlush(e));
    }
}
