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
public class IslemLogService {
    private final IslemLogRepository repository;

    public IslemLogService(IslemLogRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer logId,
            Integer kullaniciId,
            String tabloAdi,
            Integer kayitId,
            String islemTipi,
            LocalDateTime islemTarihi) {}

    private Cevap cevap(IslemLog e) {
        return new Cevap(
                e.getLogId(),
                e.getKullanici() == null ? null : e.getKullanici().getKullaniciId(),
                e.getTabloAdi(),
                e.getKayitId(),
                e.getIslemTipi(),
                e.getIslemTarihi());
    }

    private IslemLog bul(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayit bulunamadi"));
    }

    public List<Cevap> tumunuGetir() {
        return repository.findAll().stream().map(this::cevap).toList();
    }

    public Cevap idIleGetir(Integer id) {
        return cevap(bul(id));
    }
}
