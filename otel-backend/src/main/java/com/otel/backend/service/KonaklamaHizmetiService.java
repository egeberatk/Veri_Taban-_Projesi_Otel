package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class KonaklamaHizmetiService {
    private final KonaklamaHizmetiRepository repository;

    private final KonaklamaRepository konaklamaRepository;
    private final EkHizmetRepository ekHizmetRepository;

    public KonaklamaHizmetiService(KonaklamaHizmetiRepository repository,
            KonaklamaRepository konaklamaRepository, EkHizmetRepository ekHizmetRepository) {
        this.repository = repository;
        this.konaklamaRepository = konaklamaRepository;
        this.ekHizmetRepository = ekHizmetRepository;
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

    public record Istek(@NotNull @Positive Integer konaklamaId,
            @NotNull @Positive Integer hizmetId, @NotNull @Positive Integer adet) {}

    @Transactional
    public Cevap ekle(Istek istek) {
        Konaklama konaklama = konaklamaRepository.kilitliBul(istek.konaklamaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Konaklama bulunamadi"));
        if (!"aktif".equals(konaklama.getDurum()) || konaklama.getGercekCikis() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Konaklama aktif degil");
        }

        EkHizmet hizmet = ekHizmetRepository.findById(istek.hizmetId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Hizmet bulunamadi"));
        if (!"aktif".equals(hizmet.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Hizmet aktif degil");
        }

        KonaklamaHizmeti e = new KonaklamaHizmeti();
        e.setKonaklama(konaklama);
        e.setHizmet(hizmet);
        e.setAdet(istek.adet());
        e.setBirimFiyat(hizmet.getUcret());
        e.setKullanimTarihi(LocalDateTime.now());
        return cevap(repository.saveAndFlush(e));
    }
}
