package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class KullaniciService {
    private final KullaniciRepository repository;

    public KullaniciService(KullaniciRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer kullaniciId,
            String email,
            String rol,
            Boolean aktifMi) {}

    private Cevap cevap(Kullanici e) {
        return new Cevap(
                e.getKullaniciId(),
                e.getEmail(),
                e.getRol(),
                e.getAktifMi());
    }

    private Kullanici bul(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayit bulunamadi"));
    }

    public List<Cevap> tumunuGetir() {
        return repository.findAll().stream().map(this::cevap).toList();
    }

    public Cevap idIleGetir(Integer id) {
        return cevap(bul(id));
    }

    public record YetkiIstek(@NotBlank @Pattern(regexp = "MISAFIR|RESEPSIYON|YONETICI") String rol,
            @NotNull Boolean aktifMi) {}

    @Transactional
    public Cevap yetkiGuncelle(Integer id, YetkiIstek istek, String email) {
        Kullanici e = bul(id);
        if (e.getEmail().equals(email) && (!"YONETICI".equals(istek.rol()) || !istek.aktifMi())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kendi yonetici yetkinizi kaldiramazsiniz");
        }
        e.setRol(istek.rol());
        e.setAktifMi(istek.aktifMi());
        return cevap(repository.saveAndFlush(e));
    }
}
