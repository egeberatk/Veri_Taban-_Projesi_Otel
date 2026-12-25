package com.otel.backend.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import java.time.temporal.ChronoUnit;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class OdaService {
    private final OdaRepository repository;
    private final OdaTipiRepository odaTipiRepository;

    private final JdbcTemplate jdbcTemplate;
    private final SezonFiyatiRepository sezonFiyatiRepository;

    public OdaService(OdaRepository repository, OdaTipiRepository odaTipiRepository,
            JdbcTemplate jdbcTemplate, SezonFiyatiRepository sezonFiyatiRepository) {
        this.repository = repository;
        this.odaTipiRepository = odaTipiRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.sezonFiyatiRepository = sezonFiyatiRepository;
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

    public record MusaitOda(Integer odaId, String odaNumarasi, Integer odaTipiId,
            Integer kat, String durum, String tipAdi, Integer kapasite) {}

    public record FiyatCevap(long geceSayisi, BigDecimal toplam) {}

    public void tarihKontrol(LocalDate giris, LocalDate cikis) {
        if (giris == null || cikis == null || giris.isBefore(LocalDate.now())
                || !cikis.isAfter(giris) || ChronoUnit.DAYS.between(giris, cikis) > 366) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz tarih araligi");
        }
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<MusaitOda> musaitOdalariGetir(LocalDate giris, LocalDate cikis, Integer odaTipiId) {
        tarihKontrol(giris, cikis);
        return jdbcTemplate.query("CALL sp_bos_odalar(?, ?, ?)", (rs, rowNum) ->
                new MusaitOda(rs.getInt("oda_id"), rs.getString("oda_numarasi"),
                        rs.getInt("oda_tipi_id"), rs.getObject("kat", Integer.class),
                        rs.getString("durum"), rs.getString("tip_adi"), rs.getInt("kapasite")),
                java.sql.Date.valueOf(giris), java.sql.Date.valueOf(cikis), odaTipiId);
    }

    public FiyatCevap fiyatGetir(Integer id, LocalDate giris, LocalDate cikis) {
        tarihKontrol(giris, cikis);
        Oda oda = bul(id);
        List<SezonFiyati> fiyatlar = sezonFiyatiRepository
                .findByOdaTipi_OdaTipiIdAndBaslangicTarihiLessThanAndBitisTarihiGreaterThan(
                        oda.getOdaTipi().getOdaTipiId(), cikis, giris);
        BigDecimal toplam = BigDecimal.ZERO;
        for (LocalDate gece = giris; gece.isBefore(cikis); gece = gece.plusDays(1)) {
            int adet = 0;
            for (SezonFiyati fiyat : fiyatlar) {
                if (!gece.isBefore(fiyat.getBaslangicTarihi()) && gece.isBefore(fiyat.getBitisTarihi())) {
                    toplam = toplam.add(fiyat.getGecelikFiyat());
                    adet++;
                }
            }
            if (adet != 1) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Gece icin sezon fiyati eksik veya cakismali");
            }
        }
        return new FiyatCevap(ChronoUnit.DAYS.between(giris, cikis), toplam);
    }
}
