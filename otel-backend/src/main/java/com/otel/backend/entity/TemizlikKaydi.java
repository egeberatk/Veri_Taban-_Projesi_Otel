package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TemizlikKaydi")
public class TemizlikKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temizlik_id", nullable = false)
    private Integer temizlikId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "baslangic_zamani", nullable = false)
    private LocalDateTime baslangicZamani;

    @Column(name = "bitis_zamani", nullable = true)
    private LocalDateTime bitisZamani;

    @Column(name = "durum", nullable = false, length = 20)
    private String durum;

    @Column(name = "aciklama", nullable = true, length = 255)
    private String aciklama;

    public TemizlikKaydi() {
    }

    public Integer getTemizlikId() {
        return temizlikId;
    }

    public void setTemizlikId(Integer temizlikId) {
        this.temizlikId = temizlikId;
    }

    public Oda getOda() {
        return oda;
    }

    public void setOda(Oda oda) {
        this.oda = oda;
    }

    public Personel getPersonel() {
        return personel;
    }

    public void setPersonel(Personel personel) {
        this.personel = personel;
    }

    public LocalDateTime getBaslangicZamani() {
        return baslangicZamani;
    }

    public void setBaslangicZamani(LocalDateTime baslangicZamani) {
        this.baslangicZamani = baslangicZamani;
    }

    public LocalDateTime getBitisZamani() {
        return bitisZamani;
    }

    public void setBitisZamani(LocalDateTime bitisZamani) {
        this.bitisZamani = bitisZamani;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
