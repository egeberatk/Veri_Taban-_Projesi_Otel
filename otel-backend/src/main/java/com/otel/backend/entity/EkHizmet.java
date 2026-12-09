package com.otel.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "EkHizmet")
public class EkHizmet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hizmet_id", nullable = false)
    private Integer hizmetId;

    @Column(name = "hizmet_adi", nullable = false, length = 100)
    private String hizmetAdi;

    @Column(name = "aciklama", nullable = true, length = 255)
    private String aciklama;

    @Column(name = "ucret", nullable = false, precision = 10, scale = 2)
    private BigDecimal ucret;

    @Column(name = "durum", nullable = false, length = 20)
    private String durum;

    public EkHizmet() {
    }

    public Integer getHizmetId() {
        return hizmetId;
    }

    public void setHizmetId(Integer hizmetId) {
        this.hizmetId = hizmetId;
    }

    public String getHizmetAdi() {
        return hizmetAdi;
    }

    public void setHizmetAdi(String hizmetAdi) {
        this.hizmetAdi = hizmetAdi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public BigDecimal getUcret() {
        return ucret;
    }

    public void setUcret(BigDecimal ucret) {
        this.ucret = ucret;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }
}
