package com.otel.backend.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.jdbc.core.CallableStatementCallback;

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
public class KonaklamaService {
    private final KonaklamaRepository repository;

    private final RezervasyonRepository rezervasyonRepository;
    private final JdbcTemplate jdbcTemplate;

    public KonaklamaService(KonaklamaRepository repository, RezervasyonRepository rezervasyonRepository,
            JdbcTemplate jdbcTemplate) {
        this.repository = repository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Cevap(
            Integer konaklamaId,
            Integer rezervasyonId,
            LocalDateTime gercekGiris,
            LocalDateTime gercekCikis,
            String durum) {}

    private Cevap cevap(Konaklama e) {
        return new Cevap(
                e.getKonaklamaId(),
                e.getRezervasyon() == null ? null : e.getRezervasyon().getRezervasyonId(),
                e.getGercekGiris(),
                e.getGercekCikis(),
                e.getDurum());
    }

    private Konaklama bul(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayit bulunamadi"));
    }

    public record GecmisCevap(Integer konaklamaId, Integer rezervasyonId,
            String odaNumarasi, LocalDateTime gercekGiris, LocalDateTime gercekCikis,
            String durum) {}

    public List<GecmisCevap> benimGecmisKonaklamalarim(String email) {
        return repository.gecmisKonaklamalar(email).stream()
                .map(k -> new GecmisCevap(k.getKonaklamaId(),
                        k.getRezervasyon().getRezervasyonId(),
                        k.getRezervasyon().getOda().getOdaNumarasi(),
                        k.getGercekGiris(), k.getGercekCikis(), k.getDurum()))
                .toList();
    }

    public List<Cevap> tumunuGetir() {
        return repository.findAll().stream().map(this::cevap).toList();
    }

    public Cevap idIleGetir(Integer id) {
        return cevap(bul(id));
    }

    public record CheckInIstek(@NotNull @Positive Integer rezervasyonId) {}

    public record CheckOutIstek(@NotBlank @Pattern(regexp = "nakit|kart|havale") String odemeYontemi) {}

    public record CheckOutCevap(Integer konaklamaId, BigDecimal toplam, BigDecimal yeniOdeme) {}

    @Transactional
    public Cevap checkIn(CheckInIstek istek) {
        Rezervasyon rezervasyon = rezervasyonRepository.kilitliBul(istek.rezervasyonId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi"));

        Konaklama e = new Konaklama();
        e.setRezervasyon(rezervasyon);
        e.setGercekGiris(LocalDateTime.now());
        e.setDurum("aktif");
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CheckOutCevap checkOut(Integer id, CheckOutIstek istek) {
        return jdbcTemplate.execute(connection -> {
            var statement = connection.prepareCall("{CALL sp_checkout(?, ?)}");
            statement.setInt(1, id);
            statement.setString(2, istek.odemeYontemi());
            return statement;
        }, (CallableStatementCallback<CheckOutCevap>) statement -> {
            boolean sonucVar = statement.execute();
            while (!sonucVar && statement.getUpdateCount() != -1) {
                sonucVar = statement.getMoreResults();
            }
            if (sonucVar) {
                try (var rs = statement.getResultSet()) {
                    if (rs.next()) {
                        return new CheckOutCevap(rs.getInt("konaklama_id"),
                                rs.getBigDecimal("toplam"), rs.getBigDecimal("yeni_odeme"));
                    }
                }
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Check-out sonucu alinamadi");
        });
    }
}
