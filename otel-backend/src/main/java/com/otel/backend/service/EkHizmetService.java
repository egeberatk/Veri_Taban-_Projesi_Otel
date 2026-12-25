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
public class EkHizmetService {
    private final EkHizmetRepository repository;

    public EkHizmetService(EkHizmetRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer hizmetId,
            String hizmetAdi,
            String aciklama,
            BigDecimal ucret,
            String durum) {}

    private Cevap cevap(EkHizmet e) {
        return new Cevap(
                e.getHizmetId(),
                e.getHizmetAdi(),
                e.getAciklama(),
                e.getUcret(),
                e.getDurum());
    }

    private EkHizmet bul(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayit bulunamadi"));
    }

    public List<Cevap> tumunuGetir() {
        return repository.findAll().stream().map(this::cevap).toList();
    }

    public Cevap idIleGetir(Integer id) {
        return cevap(bul(id));
    }

    public record Istek(
            @NotBlank @Size(max = 100) String hizmetAdi,
            @Size(max = 255) String aciklama,
            @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal ucret,
            @NotBlank @Size(max = 20) String durum) {}

    private void uygula(EkHizmet e, Istek istek) {
        e.setHizmetAdi(istek.hizmetAdi());
        e.setAciklama(istek.aciklama());
        e.setUcret(istek.ucret());
        e.setDurum(istek.durum());
    }

    @Transactional
    public Cevap ekle(Istek istek) {
        EkHizmet e = new EkHizmet();
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap guncelle(Integer id, Istek istek) {
        EkHizmet e = bul(id);
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public void sil(Integer id) {
        repository.delete(bul(id));
        repository.flush();
    }
}
