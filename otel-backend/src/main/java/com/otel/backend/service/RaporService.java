package com.otel.backend.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Service
public class RaporService {
    private final JdbcTemplate jdbcTemplate;

    public RaporService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record GirisCikis(Integer rezervasyonId, String ad, String soyad, String odaNumarasi,
            String islem, LocalDate tarih, String durum) {}

    public record OdaDurum(Integer odaId, String odaNumarasi, String durum,
            LocalDateTime sonTemizlikTarihi) {}

    public record AylikRapor(Integer yil, Integer ay, Integer rezerveGece, Integer toplamOdaGece,
            BigDecimal dolulukOrani, BigDecimal gelir) {}

    public List<GirisCikis> bugunkuGirisCikis() {
        return jdbcTemplate.query("SELECT * FROM vw_bugunku_giris_cikis", (rs, i) ->
                new GirisCikis(rs.getInt("rezervasyon_id"), rs.getString("ad"),
                        rs.getString("soyad"), rs.getString("oda_numarasi"),
                        rs.getString("islem"), rs.getObject("tarih", LocalDate.class),
                        rs.getString("durum")));
    }

    public List<OdaDurum> odaDurumlari() {
        return jdbcTemplate.query("SELECT * FROM vw_oda_durum ORDER BY oda_numarasi", (rs, i) ->
                new OdaDurum(rs.getInt("oda_id"), rs.getString("oda_numarasi"),
                        rs.getString("durum"), rs.getObject("son_temizlik_tarihi", LocalDateTime.class)));
    }

    public AylikRapor aylikRapor(Integer yil, Integer ay) {
        if (yil < 1000 || yil > 9998 || ay < 1 || ay > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz ay veya yil");
        }
        return jdbcTemplate.queryForObject("CALL sp_aylik_rapor(?, ?)", (rs, i) ->
                new AylikRapor(rs.getInt("yil"), rs.getInt("ay"), rs.getInt("rezerve_gece"),
                        rs.getInt("toplam_oda_gece"), rs.getBigDecimal("doluluk_orani"),
                        rs.getBigDecimal("gelir")), yil, ay);
    }
}
