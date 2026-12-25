package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.*;
import java.util.List;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class TemizlikKaydiService {
    private final TemizlikKaydiRepository repository;

    private final OdaRepository odaRepository;
    private final PersonelRepository personelRepository;

    public TemizlikKaydiService(TemizlikKaydiRepository repository, OdaRepository odaRepository,
            PersonelRepository personelRepository) {
        this.repository = repository;
        this.odaRepository = odaRepository;
        this.personelRepository = personelRepository;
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

    public record Istek(@NotNull @Positive Integer odaId, @NotNull @Positive Integer personelId,
            @Size(max = 255) String aciklama) {}

    @Transactional
    public Cevap baslat(Istek istek) {
        Oda oda = odaRepository.kilitliBul(istek.odaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Oda bulunamadi"));
        Personel personel = personelRepository.findById(istek.personelId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Personel bulunamadi"));

        if (!"temizlikte".equals(oda.getDurum()) ||
                repository.existsByOda_OdaIdAndDurum(istek.odaId(), "devam_ediyor")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Oda icin temizlik baslatilamaz");
        }
        if (!Boolean.TRUE.equals(personel.getAktifMi())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Personel aktif degil");
        }

        TemizlikKaydi e = new TemizlikKaydi();
        e.setOda(oda);
        e.setPersonel(personel);
        e.setBaslangicZamani(LocalDateTime.now());
        e.setDurum("devam_ediyor");
        e.setAciklama(istek.aciklama());
        return cevap(repository.saveAndFlush(e));
    }

    @Transactional
    public Cevap tamamla(Integer id) {
        TemizlikKaydi e = repository.kilitliBul(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Temizlik kaydi bulunamadi"));
        Oda oda = odaRepository.kilitliBul(e.getOda().getOdaId()).orElseThrow();
        if (!"devam_ediyor".equals(e.getDurum()) || !"temizlikte".equals(oda.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Temizlik tamamlanamaz");
        }
        e.setBitisZamani(LocalDateTime.now());
        e.setDurum("tamamlandi");
        oda.setDurum("bos");
        return cevap(repository.saveAndFlush(e));
    }
}
