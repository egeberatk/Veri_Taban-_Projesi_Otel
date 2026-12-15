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
public class TemizlikKaydiService {
    private final TemizlikKaydiRepository repository;

    public TemizlikKaydiService(TemizlikKaydiRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer temizlikId,
            Integer odaId,
            Integer personelId,
            LocalDateTime baslangicZamani,
            LocalDateTime bitisZamani,
            String durum,
            String aciklama) {}

    private Cevap cevap(TemizlikKaydi e) {
        return new Cevap(
                e.getTemizlikId(),
                e.getOda() == null ? null : e.getOda().getOdaId(),
                e.getPersonel() == null ? null : e.getPersonel().getPersonelId(),
                e.getBaslangicZamani(),
                e.getBitisZamani(),
                e.getDurum(),
                e.getAciklama());
    }

    private TemizlikKaydi bul(Integer id) {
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
