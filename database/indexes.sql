USE OtelDB_SQL_TEST;
CREATE INDEX ix_sezon_tarih ON SezonFiyati(oda_tipi_id,baslangic_tarihi,bitis_tarihi);
CREATE INDEX ix_rez_giris ON Rezervasyon(giris_tarihi,durum);
CREATE INDEX ix_rez_cikis ON Rezervasyon(cikis_tarihi,durum);
CREATE INDEX ix_odeme_tarih ON Odeme(odeme_tarihi,durum);
SHOW INDEX FROM Rezervasyon;
SHOW INDEX FROM Oda;
SHOW INDEX FROM Misafir;
