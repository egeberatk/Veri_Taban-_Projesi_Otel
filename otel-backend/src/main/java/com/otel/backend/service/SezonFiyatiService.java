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
public class SezonFiyatiService {
    private final SezonFiyatiRepository repository;
    private final OdaTipiRepository odaTipiRepository;

    public SezonFiyatiService(SezonFiyatiRepository repository, OdaTipiRepository odaTipiRepository) {
        this.repository = repository;
        this.odaTipiRepository = odaTipiRepository;
    }

    public record Cevap(
            Integer sezonFiyatiId,
            Integer odaTipiId,
            String sezonAdi,
            LocalDate baslangicTarihi,
            LocalDate bitisTarihi,
            BigDecimal gecelikFiyat) {}

    private Cevap cevap(SezonFiyati e) {
        return new Cevap(
                e.getSezonFiyatiId(),
                e.getOdaTipi() == null ? null : e.getOdaTipi().getOdaTipiId(),
                e.getSezonAdi(),
                e.getBaslangicTarihi(),
                e.getBitisTarihi(),
                e.getGecelikFiyat());
    }

    private SezonFiyati bul(Integer id) {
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
            @NotNull @Positive Integer odaTipiId,
            @NotBlank @Size(max = 50) String sezonAdi,
            @NotNull LocalDate baslangicTarihi,
            @NotNull LocalDate bitisTarihi,
            @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal gecelikFiyat) {}

    private void uygula(SezonFiyati e, Istek istek) {
        if (!istek.bitisTarihi().isAfter(istek.baslangicTarihi())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bitis tarihi baslangictan sonra olmali");
        }
        // Ayni oda tipi icin [baslangic, bitis) araliklari cakismamali.
        // Es zamanli yazmalar icin DB seviyesinde kural ayrica gereklidir.
        for (SezonFiyati mevcut : repository.findAll()) {
            if (!java.util.Objects.equals(mevcut.getSezonFiyatiId(), e.getSezonFiyatiId())
                    && mevcut.getOdaTipi().getOdaTipiId().equals(istek.odaTipiId())
                    && mevcut.getBaslangicTarihi().isBefore(istek.bitisTarihi())
                    && mevcut.getBitisTarihi().isAfter(istek.baslangicTarihi())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Sezon tarihleri cakisiyor");
            }
        }
        e.setOdaTipi(odaTipiRepository.findById(istek.odaTipiId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OdaTipi bulunamadi")));
        e.setSezonAdi(istek.sezonAdi());
        e.setBaslangicTarihi(istek.baslangicTarihi());
        e.setBitisTarihi(istek.bitisTarihi());
        e.setGecelikFiyat(istek.gecelikFiyat());
    }

    @Transactional
    public Cevap ekle(Istek istek) {
        SezonFiyati e = new SezonFiyati();
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap guncelle(Integer id, Istek istek) {
        SezonFiyati e = bul(id);
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public void sil(Integer id) {
        repository.delete(bul(id));
        repository.flush();
    }
}
