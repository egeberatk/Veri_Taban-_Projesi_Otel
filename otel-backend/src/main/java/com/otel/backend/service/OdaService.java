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
public class OdaService {
    private final OdaRepository repository;
    private final OdaTipiRepository odaTipiRepository;

    public OdaService(OdaRepository repository, OdaTipiRepository odaTipiRepository) {
        this.repository = repository;
        this.odaTipiRepository = odaTipiRepository;
    }

    public record Cevap(
            Integer odaId,
            String odaNumarasi,
            Integer odaTipiId,
            Integer kat,
            String durum) {}

    private Cevap cevap(Oda e) {
        return new Cevap(
                e.getOdaId(),
                e.getOdaNumarasi(),
                e.getOdaTipi() == null ? null : e.getOdaTipi().getOdaTipiId(),
                e.getKat(),
                e.getDurum());
    }

    private Oda bul(Integer id) {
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
            @NotBlank @Size(max = 10) String odaNumarasi,
            @NotNull @Positive Integer odaTipiId,
            Integer kat) {}

    private void uygula(Oda e, Istek istek) {
        e.setOdaNumarasi(istek.odaNumarasi());
        e.setOdaTipi(odaTipiRepository.findById(istek.odaTipiId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OdaTipi bulunamadi")));
        e.setKat(istek.kat());
    }

    @Transactional
    public Cevap ekle(Istek istek) {
        Oda e = new Oda();
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap guncelle(Integer id, Istek istek) {
        Oda e = bul(id);
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public void sil(Integer id) {
        repository.delete(bul(id));
        repository.flush();
    }
}
