USE OtelDB_SQL_TEST;

SET @konaklama_id = (
    SELECT MIN(k.konaklama_id)
    FROM Konaklama k
    JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
    JOIN Oda o ON o.oda_id = r.oda_id
    WHERE k.durum = 'aktif' AND k.gercek_cikis IS NULL
      AND k.gercek_giris <= NOW() AND r.durum = 'konakliyor'
      AND o.durum = 'dolu'
);

SELECT @konaklama_id AS aktif_konaklama_id;

SELECT 'Once' AS asama, k.konaklama_id, k.gercek_cikis,
       k.durum AS konaklama_durumu, r.durum AS rezervasyon_durumu,
       o.durum AS oda_durumu,
       (SELECT COUNT(*) FROM Odeme WHERE rezervasyon_id = r.rezervasyon_id) AS odeme_sayisi,
       (SELECT COALESCE(SUM(tutar), 0) FROM Odeme
        WHERE rezervasyon_id = r.rezervasyon_id AND durum = 'basarili') AS odenen_tutar
FROM Konaklama k
JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
JOIN Oda o ON o.oda_id = r.oda_id
WHERE k.konaklama_id = @konaklama_id;

CALL sp_checkout(@konaklama_id, 'gecersiz');

SELECT 'Sonra' AS asama, k.konaklama_id, k.gercek_cikis,
       k.durum AS konaklama_durumu, r.durum AS rezervasyon_durumu,
       o.durum AS oda_durumu,
       (SELECT COUNT(*) FROM Odeme WHERE rezervasyon_id = r.rezervasyon_id) AS odeme_sayisi,
       (SELECT COALESCE(SUM(tutar), 0) FROM Odeme
        WHERE rezervasyon_id = r.rezervasyon_id AND durum = 'basarili') AS odenen_tutar
FROM Konaklama k
JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
JOIN Oda o ON o.oda_id = r.oda_id
WHERE k.konaklama_id = @konaklama_id;
