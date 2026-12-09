package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Konaklama")
public class Konaklama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_id", nullable = false)
    private Integer konaklamaId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rezervasyon_id", nullable = false, unique = true)
    private Rezervasyon rezervasyon;

    @Column(name = "gercek_giris", nullable = false)
    private LocalDateTime gercekGiris;

    @Column(name = "gercek_cikis", nullable = true)
    private LocalDateTime gercekCikis;

    @Column(name = "durum", nullable = false, length = 20)
    private String durum;

    public Konaklama() {
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public Rezervasyon getRezervasyon() {
        return rezervasyon;
    }

    public void setRezervasyon(Rezervasyon rezervasyon) {
        this.rezervasyon = rezervasyon;
    }

    public LocalDateTime getGercekGiris() {
        return gercekGiris;
    }

    public void setGercekGiris(LocalDateTime gercekGiris) {
        this.gercekGiris = gercekGiris;
    }

    public LocalDateTime getGercekCikis() {
        return gercekCikis;
    }

    public void setGercekCikis(LocalDateTime gercekCikis) {
        this.gercekCikis = gercekCikis;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }
}
