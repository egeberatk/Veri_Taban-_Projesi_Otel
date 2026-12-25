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
public class OdemeService {
    private final OdemeRepository repository;

    private final KonaklamaRepository konaklamaRepository;
    private final RezervasyonService rezervasyonService;

    public OdemeService(OdemeRepository repository, KonaklamaRepository konaklamaRepository,
            RezervasyonService rezervasyonService) {
        this.repository = repository;
        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonService = rezervasyonService;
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

    public record Istek(@NotNull @Positive Integer rezervasyonId,
            @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal tutar,
            @NotBlank @Pattern(regexp = "nakit|kart|havale") String odemeYontemi) {}

    @Transactional
    public Cevap ekle(Istek istek) {
        Konaklama konaklama = konaklamaRepository.rezervasyonIleKilitliBul(istek.rezervasyonId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Aktif konaklama bulunamadi"));
        if (!"aktif".equals(konaklama.getDurum()) || konaklama.getGercekCikis() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Aktif konaklama bulunamadi");
        }

        BigDecimal toplam = rezervasyonService.toplamHesapla(istek.rezervasyonId());
        BigDecimal odenen = rezervasyonService.odenenTutar(istek.rezervasyonId());
        if (istek.tutar().compareTo(toplam.subtract(odenen)) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Odeme tutari borctan fazla olamaz");
        }

        Odeme e = new Odeme();
        e.setRezervasyon(konaklama.getRezervasyon());
        e.setTutar(istek.tutar());
        e.setOdemeYontemi(istek.odemeYontemi());
        e.setOdemeTarihi(LocalDateTime.now());
        e.setDurum("basarili");
        return cevap(repository.saveAndFlush(e));
    }
}
