package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "IslemLog")
public class IslemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id", nullable = false)
    private Integer logId;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "kullanici_id", nullable = true)
    private Kullanici kullanici;

    @Column(name = "tablo_adi", nullable = false, length = 50)
    private String tabloAdi;

    @Column(name = "kayit_id", nullable = false)
    private Integer kayitId;

    @Column(name = "islem_tipi", nullable = false, length = 10)
    private String islemTipi;

    @Column(name = "islem_tarihi", nullable = false, insertable = false, updatable = false)
    private LocalDateTime islemTarihi;

    @Column(name = "eski_deger", nullable = true, columnDefinition = "TEXT")
    private String eskiDeger;

    @Column(name = "yeni_deger", nullable = true, columnDefinition = "TEXT")
    private String yeniDeger;

    public IslemLog() {
    }

    public Integer getLogId() {
        return logId;
    }

    public void setLogId(Integer logId) {
        this.logId = logId;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public String getTabloAdi() {
        return tabloAdi;
    }

    public void setTabloAdi(String tabloAdi) {
        this.tabloAdi = tabloAdi;
    }

    public Integer getKayitId() {
        return kayitId;
    }

    public void setKayitId(Integer kayitId) {
        this.kayitId = kayitId;
    }

    public String getIslemTipi() {
        return islemTipi;
    }

    public void setIslemTipi(String islemTipi) {
        this.islemTipi = islemTipi;
    }

    public LocalDateTime getIslemTarihi() {
        return islemTarihi;
    }

    public void setIslemTarihi(LocalDateTime islemTarihi) {
        this.islemTarihi = islemTarihi;
    }

    public String getEskiDeger() {
        return eskiDeger;
    }

    public void setEskiDeger(String eskiDeger) {
        this.eskiDeger = eskiDeger;
    }

    public String getYeniDeger() {
        return yeniDeger;
    }

    public void setYeniDeger(String yeniDeger) {
        this.yeniDeger = yeniDeger;
    }
}
