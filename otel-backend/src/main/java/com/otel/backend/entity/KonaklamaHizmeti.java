package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "KonaklamaHizmeti")
public class KonaklamaHizmeti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kullanim_id", nullable = false)
    private Integer kullanimId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hizmet_id", nullable = false)
    private EkHizmet hizmet;

    @Column(name = "adet", nullable = false)
    private Integer adet;

    @Column(name = "kullanim_tarihi", nullable = false)
    private LocalDateTime kullanimTarihi;

    @Column(name = "birim_fiyat", nullable = false, precision = 10, scale = 2)
    private BigDecimal birimFiyat;

    public KonaklamaHizmeti() {
    }

    public Integer getKullanimId() {
        return kullanimId;
    }

    public void setKullanimId(Integer kullanimId) {
        this.kullanimId = kullanimId;
    }

    public Konaklama getKonaklama() {
        return konaklama;
    }

    public void setKonaklama(Konaklama konaklama) {
        this.konaklama = konaklama;
    }

    public EkHizmet getHizmet() {
        return hizmet;
    }

    public void setHizmet(EkHizmet hizmet) {
        this.hizmet = hizmet;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }

    public LocalDateTime getKullanimTarihi() {
        return kullanimTarihi;
    }

    public void setKullanimTarihi(LocalDateTime kullanimTarihi) {
        this.kullanimTarihi = kullanimTarihi;
    }

    public BigDecimal getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(BigDecimal birimFiyat) {
        this.birimFiyat = birimFiyat;
    }
}
