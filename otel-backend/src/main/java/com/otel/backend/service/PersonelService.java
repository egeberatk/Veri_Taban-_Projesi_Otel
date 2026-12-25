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
public class PersonelService {
    private final PersonelRepository repository;

    public PersonelService(PersonelRepository repository) {
        this.repository = repository;
    }

    public record Cevap(
            Integer personelId,
            Integer kullaniciId,
            String ad,
            String soyad,
            String telefon,
            String gorev,
            LocalDate iseBaslamaTarihi,
            Boolean aktifMi) {}

    private Cevap cevap(Personel e) {
        return new Cevap(
                e.getPersonelId(),
                e.getKullanici() == null ? null : e.getKullanici().getKullaniciId(),
                e.getAd(),
                e.getSoyad(),
                e.getTelefon(),
                e.getGorev(),
                e.getIseBaslamaTarihi(),
                e.getAktifMi());
    }

    private Personel bul(Integer id) {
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
            @NotBlank @Size(max = 45) String ad,
            @NotBlank @Size(max = 45) String soyad,
            @Size(max = 20) String telefon,
            @NotBlank @Size(max = 50) String gorev,
            @NotNull LocalDate iseBaslamaTarihi,
            @NotNull Boolean aktifMi) {}

    private void uygula(Personel e, Istek istek) {
        e.setAd(istek.ad());
        e.setSoyad(istek.soyad());
        e.setTelefon(istek.telefon());
        e.setGorev(istek.gorev());
        e.setIseBaslamaTarihi(istek.iseBaslamaTarihi());
        e.setAktifMi(istek.aktifMi());
    }

    @Transactional
    public Cevap ekle(Istek istek) {
        Personel e = new Personel();
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap guncelle(Integer id, Istek istek) {
        Personel e = bul(id);
        uygula(e, istek);
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public void sil(Integer id) {
        repository.delete(bul(id));
        repository.flush();
    }
}
