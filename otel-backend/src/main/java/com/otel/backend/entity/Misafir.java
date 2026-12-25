package com.otel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Misafir")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "misafir_id", nullable = false)
    private Integer misafirId;

    @Column(name = "ad", nullable = false, length = 45)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 45)
    private String soyad;

    @Column(name = "telefon", nullable = true, length = 20)
    private String telefon;

    @Column(name = "email", nullable = true, unique = true, length = 100)
    private String email;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "kullanici_id", nullable = true, unique = true)
    private Kullanici kullanici;

    public Misafir() {
    }

    public Integer getMisafirId() {
        return misafirId;
    }

    public void setMisafirId(Integer misafirId) {
        this.misafirId = misafirId;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }
}
