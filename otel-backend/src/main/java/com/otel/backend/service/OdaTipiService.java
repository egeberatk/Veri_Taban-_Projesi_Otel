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
public class OdaTipiService {
    private final OdaTipiRepository repository;

    public OdaTipiService(OdaTipiRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer odaTipiId,
            String tipAdi,
            String aciklama,
            Integer kapasite) {}

    private Cevap cevap(OdaTipi e) {
        return new Cevap(
                e.getOdaTipiId(),
                e.getTipAdi(),
                e.getAciklama(),
                e.getKapasite());
    }

    private OdaTipi bul(Integer id) {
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
            @NotBlank @Size(max = 50) String tipAdi,
            @Size(max = 255) String aciklama,
            @NotNull @Positive Integer kapasite) {}

    private void uygula(OdaTipi e, Istek istek) {
        e.setTipAdi(istek.tipAdi());
        e.setAciklama(istek.aciklama());
        e.setKapasite(istek.kapasite());
    }

    @Transactional
    public Cevap ekle(Istek istek) {
        OdaTipi e = new OdaTipi();
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap guncelle(Integer id, Istek istek) {
        OdaTipi e = bul(id);
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public void sil(Integer id) {
        repository.delete(bul(id));
        repository.flush();
    }
}
