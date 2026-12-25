CREATE DATABASE IF NOT EXISTS `OtelDB_SQL_TEST` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `OtelDB_SQL_TEST`;

CREATE TABLE `Kullanici` (
    `kullanici_id` INT NOT NULL AUTO_INCREMENT,
    `email` VARCHAR(255) NOT NULL,
    `sifre_hash` VARCHAR(255) NOT NULL,
    `rol` VARCHAR(20) NOT NULL,
    `aktif_mi` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`kullanici_id`),
    UNIQUE KEY `uq_email` (`email`),
    CONSTRAINT `ck_Kullanici_1` CHECK (aktif_mi IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE `Misafir` (
    `misafir_id` INT NOT NULL AUTO_INCREMENT,
    `ad` VARCHAR(45) NOT NULL,
    `soyad` VARCHAR(45) NOT NULL,
    `telefon` VARCHAR(20) NULL,
    `email` VARCHAR(100) NULL,
    `kullanici_id` INT NULL,
    PRIMARY KEY (`misafir_id`),
    UNIQUE KEY `uq_email` (`email`),
    UNIQUE KEY `ix_kullanici_id` (`kullanici_id`),
    CONSTRAINT `fk_Misafir_kullanici_id` FOREIGN KEY (`kullanici_id`) REFERENCES `Kullanici` (`kullanici_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB;

CREATE TABLE `Personel` (
    `personel_id` INT NOT NULL AUTO_INCREMENT,
    `kullanici_id` INT NULL,
    `ad` VARCHAR(45) NOT NULL,
    `soyad` VARCHAR(45) NOT NULL,
    `telefon` VARCHAR(20) NULL,
    `gorev` VARCHAR(50) NOT NULL,
    `ise_baslama_tarihi` DATE NOT NULL,
    `aktif_mi` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`personel_id`),
    UNIQUE KEY `ix_kullanici_id` (`kullanici_id`),
    CONSTRAINT `fk_Personel_kullanici_id` FOREIGN KEY (`kullanici_id`) REFERENCES `Kullanici` (`kullanici_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_Personel_1` CHECK (aktif_mi IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE `OdaTipi` (
    `oda_tipi_id` INT NOT NULL AUTO_INCREMENT,
    `tip_adi` VARCHAR(50) NOT NULL,
    `aciklama` VARCHAR(255) NULL,
    `kapasite` INT NOT NULL,
    PRIMARY KEY (`oda_tipi_id`),
    UNIQUE KEY `uq_tip_adi` (`tip_adi`),
    CONSTRAINT `ck_OdaTipi_1` CHECK (kapasite > 0)
) ENGINE=InnoDB;

CREATE TABLE `Oda` (
    `oda_id` INT NOT NULL AUTO_INCREMENT,
    `oda_numarasi` VARCHAR(10) NOT NULL,
    `oda_tipi_id` INT NOT NULL,
    `kat` INT NULL,
    `durum` VARCHAR(20) NOT NULL DEFAULT 'bos',
    PRIMARY KEY (`oda_id`),
    UNIQUE KEY `uq_oda_numarasi` (`oda_numarasi`),
    KEY `ix_oda_tipi_id` (`oda_tipi_id`),
    CONSTRAINT `fk_Oda_oda_tipi_id` FOREIGN KEY (`oda_tipi_id`) REFERENCES `OdaTipi` (`oda_tipi_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB;

CREATE TABLE `SezonFiyati` (
    `sezon_fiyati_id` INT NOT NULL AUTO_INCREMENT,
    `oda_tipi_id` INT NOT NULL,
    `sezon_adi` VARCHAR(50) NOT NULL,
    `baslangic_tarihi` DATE NOT NULL,
    `bitis_tarihi` DATE NOT NULL,
    `gecelik_fiyat` DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (`sezon_fiyati_id`),
    KEY `ix_oda_tipi_id` (`oda_tipi_id`),
    CONSTRAINT `fk_SezonFiyati_oda_tipi_id` FOREIGN KEY (`oda_tipi_id`) REFERENCES `OdaTipi` (`oda_tipi_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_SezonFiyati_1` CHECK (bitis_tarihi > baslangic_tarihi),
    CONSTRAINT `ck_SezonFiyati_2` CHECK (gecelik_fiyat > 0)
) ENGINE=InnoDB;

CREATE TABLE `Rezervasyon` (
    `rezervasyon_id` INT NOT NULL AUTO_INCREMENT,
    `misafir_id` INT NOT NULL,
    `oda_id` INT NOT NULL,
    `giris_tarihi` DATE NOT NULL,
    `cikis_tarihi` DATE NOT NULL,
    `rezervasyon_tarihi` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `durum` VARCHAR(20) NOT NULL DEFAULT 'beklemede',
    PRIMARY KEY (`rezervasyon_id`),
    KEY `ix_rez_tarihler` (`oda_id`, `giris_tarihi`, `cikis_tarihi`),
    KEY `ix_misafir_id` (`misafir_id`),
    KEY `ix_oda_id` (`oda_id`),
    CONSTRAINT `fk_Rezervasyon_misafir_id` FOREIGN KEY (`misafir_id`) REFERENCES `Misafir` (`misafir_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `fk_Rezervasyon_oda_id` FOREIGN KEY (`oda_id`) REFERENCES `Oda` (`oda_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_Rezervasyon_1` CHECK (cikis_tarihi > giris_tarihi)
) ENGINE=InnoDB;

CREATE TABLE `Konaklama` (
    `konaklama_id` INT NOT NULL AUTO_INCREMENT,
    `rezervasyon_id` INT NOT NULL,
    `gercek_giris` DATETIME NOT NULL,
    `gercek_cikis` DATETIME NULL,
    `durum` VARCHAR(20) NOT NULL,
    PRIMARY KEY (`konaklama_id`),
    UNIQUE KEY `ix_rezervasyon_id` (`rezervasyon_id`),
    CONSTRAINT `fk_Konaklama_rezervasyon_id` FOREIGN KEY (`rezervasyon_id`) REFERENCES `Rezervasyon` (`rezervasyon_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_Konaklama_1` CHECK (gercek_cikis IS NULL OR gercek_cikis >= gercek_giris)
) ENGINE=InnoDB;

CREATE TABLE `Odeme` (
    `odeme_id` INT NOT NULL AUTO_INCREMENT,
    `rezervasyon_id` INT NOT NULL,
    `tutar` DECIMAL(10,2) NOT NULL,
    `odeme_tarihi` DATETIME NOT NULL,
    `odeme_yontemi` VARCHAR(30) NOT NULL,
    `durum` VARCHAR(20) NOT NULL,
    PRIMARY KEY (`odeme_id`),
    KEY `ix_rezervasyon_id` (`rezervasyon_id`),
    CONSTRAINT `fk_Odeme_rezervasyon_id` FOREIGN KEY (`rezervasyon_id`) REFERENCES `Rezervasyon` (`rezervasyon_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_Odeme_1` CHECK (tutar > 0)
) ENGINE=InnoDB;

CREATE TABLE `EkHizmet` (
    `hizmet_id` INT NOT NULL AUTO_INCREMENT,
    `hizmet_adi` VARCHAR(100) NOT NULL,
    `aciklama` VARCHAR(255) NULL,
    `ucret` DECIMAL(10,2) NOT NULL,
    `durum` VARCHAR(20) NOT NULL,
    PRIMARY KEY (`hizmet_id`),
    CONSTRAINT `ck_EkHizmet_1` CHECK (ucret >= 0)
) ENGINE=InnoDB;

CREATE TABLE `KonaklamaHizmeti` (
    `kullanim_id` INT NOT NULL AUTO_INCREMENT,
    `konaklama_id` INT NOT NULL,
    `hizmet_id` INT NOT NULL,
    `adet` INT NOT NULL,
    `kullanim_tarihi` DATETIME NOT NULL,
    `birim_fiyat` DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (`kullanim_id`),
    KEY `ix_konaklama_id` (`konaklama_id`),
    KEY `ix_hizmet_id` (`hizmet_id`),
    CONSTRAINT `fk_KonaklamaHizmeti_konaklama_id` FOREIGN KEY (`konaklama_id`) REFERENCES `Konaklama` (`konaklama_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `fk_KonaklamaHizmeti_hizmet_id` FOREIGN KEY (`hizmet_id`) REFERENCES `EkHizmet` (`hizmet_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_KonaklamaHizmeti_1` CHECK (adet > 0),
    CONSTRAINT `ck_KonaklamaHizmeti_2` CHECK (birim_fiyat >= 0)
) ENGINE=InnoDB;

CREATE TABLE `TemizlikKaydi` (
    `temizlik_id` INT NOT NULL AUTO_INCREMENT,
    `oda_id` INT NOT NULL,
    `personel_id` INT NOT NULL,
    `baslangic_zamani` DATETIME NOT NULL,
    `bitis_zamani` DATETIME NULL,
    `durum` VARCHAR(20) NOT NULL,
    `aciklama` VARCHAR(255) NULL,
    PRIMARY KEY (`temizlik_id`),
    KEY `ix_oda_id` (`oda_id`),
    KEY `ix_personel_id` (`personel_id`),
    CONSTRAINT `fk_TemizlikKaydi_oda_id` FOREIGN KEY (`oda_id`) REFERENCES `Oda` (`oda_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `fk_TemizlikKaydi_personel_id` FOREIGN KEY (`personel_id`) REFERENCES `Personel` (`personel_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT `ck_TemizlikKaydi_1` CHECK (bitis_zamani IS NULL OR bitis_zamani >= baslangic_zamani)
) ENGINE=InnoDB;

CREATE TABLE `IslemLog` (
    `log_id` INT NOT NULL AUTO_INCREMENT,
    `kullanici_id` INT NULL,
    `tablo_adi` VARCHAR(50) NOT NULL,
    `kayit_id` INT NOT NULL,
    `islem_tipi` VARCHAR(10) NOT NULL,
    `islem_tarihi` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `eski_deger` TEXT NULL,
    `yeni_deger` TEXT NULL,
    PRIMARY KEY (`log_id`),
    KEY `ix_kullanici_id` (`kullanici_id`),
    CONSTRAINT `fk_IslemLog_kullanici_id` FOREIGN KEY (`kullanici_id`) REFERENCES `Kullanici` (`kullanici_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB;

SELECT COUNT(*) AS tablo_sayisi FROM information_schema.tables WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE';
SELECT COUNT(*) AS fk_sayisi FROM information_schema.referential_constraints WHERE constraint_schema = DATABASE();
