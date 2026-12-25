package com.otel.backend.service;

import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.CallableStatementCallback;
import java.sql.Types;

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
public class RezervasyonService {
    private final RezervasyonRepository repository;

    private final MisafirRepository misafirRepository;
    private final OdaRepository odaRepository;
    private final OdaService odaService;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbcTemplate;

    public RezervasyonService(RezervasyonRepository repository, MisafirRepository misafirRepository,
            OdaRepository odaRepository, OdaService odaService, EntityManager entityManager,
            JdbcTemplate jdbcTemplate) {
        this.repository = repository;
        this.misafirRepository = misafirRepository;
        this.odaRepository = odaRepository;
        this.odaService = odaService;
        this.entityManager = entityManager;
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Cevap(
            Integer rezervasyonId,
            Integer misafirId,
            Integer odaId,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            LocalDateTime rezervasyonTarihi,
            String durum) {}

    private Cevap cevap(Rezervasyon e) {
        return new Cevap(
                e.getRezervasyonId(),
                e.getMisafir() == null ? null : e.getMisafir().getMisafirId(),
                e.getOda() == null ? null : e.getOda().getOdaId(),
                e.getGirisTarihi(),
                e.getCikisTarihi(),
                e.getRezervasyonTarihi(),
                e.getDurum());
    }

    private Rezervasyon bul(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayit bulunamadi"));
    }

    public List<Cevap> tumunuGetir() {
        return repository.findAll().stream().map(this::cevap).toList();
    }

    public Cevap idIleGetir(Integer id) {
        return cevap(bul(id));
    }

    public record Istek(@NotNull @Positive Integer misafirId,
            @NotNull @Positive Integer odaId,
            @NotNull LocalDate girisTarihi, @NotNull LocalDate cikisTarihi) {}

    public record MisafirIstek(@NotNull @Positive Integer odaId,
            @NotNull LocalDate girisTarihi, @NotNull LocalDate cikisTarihi) {}

    public record TutarCevap(BigDecimal toplam, BigDecimal odenen, BigDecimal kalan) {}

    private Misafir girisYapanMisafir(String email) {
        return misafirRepository.findByKullanici_Email(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "Misafir profili bulunamadi"));
    }

    private void sahibiMi(Rezervasyon rezervasyon, String email) {
        if (!rezervasyon.getMisafir().getMisafirId().equals(girisYapanMisafir(email).getMisafirId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi");
        }
    }

    public List<Cevap> benimRezervasyonlarim(String email) {
        return repository.findByMisafir_MisafirIdOrderByGirisTarihiDesc(
                girisYapanMisafir(email).getMisafirId()).stream().map(this::cevap).toList();
    }

    public Cevap benimRezervasyonum(Integer id, String email) {
        Rezervasyon e = bul(id);
        sahibiMi(e, email);
        return cevap(e);
    }

    private Cevap olustur(Misafir misafir, Integer odaId, LocalDate giris, LocalDate cikis) {
        odaService.tarihKontrol(giris, cikis);
        Oda oda = odaRepository.kilitliBul(odaId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Oda bulunamadi"));
        if ("bakimda".equals(oda.getDurum()) ||
                (giris.equals(LocalDate.now()) && !"bos".equals(oda.getDurum()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Oda musait degil");
        }

        Rezervasyon e = new Rezervasyon();
        e.setMisafir(misafir);
        e.setOda(oda);
        e.setGirisTarihi(giris);
        e.setCikisTarihi(cikis);
        e.setDurum("beklemede");
        repository.saveAndFlush(e);
        toplamHesapla(e.getRezervasyonId());
        entityManager.refresh(e);
        return cevap(e);
    }

    @Transactional
    public Cevap ekle(Istek istek) {
        Misafir misafir = misafirRepository.findById(istek.misafirId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Misafir bulunamadi"));
        return olustur(misafir, istek.odaId(), istek.girisTarihi(), istek.cikisTarihi());
    }

    @Transactional
    public Cevap benimIcinEkle(MisafirIstek istek, String email) {
        return olustur(girisYapanMisafir(email), istek.odaId(), istek.girisTarihi(), istek.cikisTarihi());
    }

    private Rezervasyon kilitliBul(Integer id) {
        return repository.kilitliBul(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi"));
    }

    @Transactional
    public Cevap onayla(Integer id) {
        Rezervasyon e = kilitliBul(id);
        if (!"beklemede".equals(e.getDurum()) || !e.getCikisTarihi().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Rezervasyon onaylanamaz");
        }
        e.setDurum("onaylandi");
        return cevap(repository.saveAndFlush(e));
    }

    private Cevap iptal(Rezervasyon e) {
        if (!List.of("beklemede", "onaylandi").contains(e.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Rezervasyon iptal edilemez");
        }
        e.setDurum("iptal");
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap iptalEt(Integer id) {
        return iptal(kilitliBul(id));
    }

    @Transactional
    public Cevap benimkiniIptalEt(Integer id, String email) {
        Rezervasyon e = kilitliBul(id);
        sahibiMi(e, email);
        return iptal(e);
    }

    public BigDecimal toplamHesapla(Integer id) {
        return jdbcTemplate.execute(connection -> {
            var statement = connection.prepareCall("{CALL sp_konaklama_tutari(?, ?)}");
            statement.setInt(1, id);
            statement.registerOutParameter(2, Types.DECIMAL);
            return statement;
        }, (CallableStatementCallback<BigDecimal>) statement -> {
            statement.execute();
            return statement.getBigDecimal(2);
        });
    }

    public BigDecimal odenenTutar(Integer id) {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(tutar), 0) FROM Odeme WHERE rezervasyon_id = ? AND durum = 'basarili'",
                BigDecimal.class, id);
    }

    private TutarCevap tutar(Rezervasyon e) {
        BigDecimal odenen = odenenTutar(e.getRezervasyonId());
        if ("iptal".equals(e.getDurum()) || "tamamlandi".equals(e.getDurum())) {
            return new TutarCevap(odenen, odenen, BigDecimal.ZERO);
        }
        BigDecimal toplam = toplamHesapla(e.getRezervasyonId());
        return new TutarCevap(toplam, odenen, toplam.subtract(odenen));
    }

    @Transactional
    public TutarCevap tutarGetir(Integer id) {
        return tutar(bul(id));
    }

    @Transactional
    public TutarCevap benimTutarim(Integer id, String email) {
        Rezervasyon e = bul(id);
        sahibiMi(e, email);
        return tutar(e);
    }
}
