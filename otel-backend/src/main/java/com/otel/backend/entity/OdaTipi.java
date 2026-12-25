package com.otel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "OdaTipi")
public class OdaTipi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_tipi_id", nullable = false)
    private Integer odaTipiId;

    @Column(name = "tip_adi", nullable = false, unique = true, length = 50)
    private String tipAdi;

    @Column(name = "aciklama", nullable = true, length = 255)
    private String aciklama;

    @Column(name = "kapasite", nullable = false)
    private Integer kapasite;

    public OdaTipi() {
    }

    public Integer getOdaTipiId() {
        return odaTipiId;
    }

    public void setOdaTipiId(Integer odaTipiId) {
        this.odaTipiId = odaTipiId;
    }

    public String getTipAdi() {
        return tipAdi;
    }

    public void setTipAdi(String tipAdi) {
        this.tipAdi = tipAdi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public Integer getKapasite() {
        return kapasite;
    }

    public void setKapasite(Integer kapasite) {
        this.kapasite = kapasite;
    }
}
