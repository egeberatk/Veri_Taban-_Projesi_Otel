package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Personel")
public class Personel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "personel_id", nullable = false)
    private Integer personelId;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "kullanici_id", nullable = true, unique = true)
    private Kullanici kullanici;

    @Column(name = "ad", nullable = false, length = 45)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 45)
    private String soyad;

    @Column(name = "telefon", nullable = true, length = 20)
    private String telefon;

    @Column(name = "gorev", nullable = false, length = 50)
    private String gorev;

    @Column(name = "ise_baslama_tarihi", nullable = false)
    private LocalDate iseBaslamaTarihi;

    @Column(name = "aktif_mi", nullable = false)
    private Boolean aktifMi = true;

    public Personel() {
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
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

    public String getGorev() {
        return gorev;
    }

    public void setGorev(String gorev) {
        this.gorev = gorev;
    }

    public LocalDate getIseBaslamaTarihi() {
        return iseBaslamaTarihi;
    }

    public void setIseBaslamaTarihi(LocalDate iseBaslamaTarihi) {
        this.iseBaslamaTarihi = iseBaslamaTarihi;
    }

    public Boolean getAktifMi() {
        return aktifMi;
    }

    public void setAktifMi(Boolean aktifMi) {
        this.aktifMi = aktifMi;
    }
}
