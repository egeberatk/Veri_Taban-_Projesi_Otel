USE OtelDB_SQL_TEST;
CREATE VIEW vw_bugunku_giris_cikis AS
SELECT r.rezervasyon_id,m.ad,m.soyad,o.oda_numarasi,'giris' AS islem,r.giris_tarihi AS tarih,r.durum
FROM Rezervasyon r JOIN Misafir m ON m.misafir_id=r.misafir_id JOIN Oda o ON o.oda_id=r.oda_id
WHERE r.giris_tarihi=CURRENT_DATE AND r.durum IN ('onaylandi','konakliyor')
UNION ALL
SELECT r.rezervasyon_id,m.ad,m.soyad,o.oda_numarasi,'cikis',r.cikis_tarihi,r.durum
FROM Rezervasyon r JOIN Misafir m ON m.misafir_id=r.misafir_id JOIN Oda o ON o.oda_id=r.oda_id
WHERE r.cikis_tarihi=CURRENT_DATE AND r.durum IN ('onaylandi','konakliyor');
CREATE VIEW vw_oda_durum AS
SELECT o.oda_id,o.oda_numarasi,o.durum,MAX(t.bitis_zamani) AS son_temizlik_tarihi
FROM Oda o LEFT JOIN TemizlikKaydi t ON t.oda_id=o.oda_id AND t.durum='tamamlandi'
GROUP BY o.oda_id,o.oda_numarasi,o.durum;
