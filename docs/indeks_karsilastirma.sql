USE OtelDB_SQL_TEST;

SET @giris = (SELECT MIN(giris_tarihi) FROM Rezervasyon);
SET @oda_no = (SELECT MIN(oda_numarasi) FROM Oda);
SET @email = (SELECT MIN(email) FROM Misafir);

SELECT 'Rezervasyon - indeksli' AS sorgu;
EXPLAIN ANALYZE
SELECT * FROM Rezervasyon FORCE INDEX (ix_rez_giris)
WHERE giris_tarihi = @giris;

SELECT 'Rezervasyon - indekssiz' AS sorgu;
EXPLAIN ANALYZE
SELECT * FROM Rezervasyon IGNORE INDEX (ix_rez_giris, ix_rez_tarihler, ix_rez_cikis, ix_oda_id, ix_misafir_id)
WHERE giris_tarihi = @giris;

SELECT 'Oda - indeksli' AS sorgu;
EXPLAIN ANALYZE
SELECT * FROM Oda FORCE INDEX (uq_oda_numarasi)
WHERE oda_numarasi = @oda_no;

SELECT 'Oda - indekssiz' AS sorgu;
EXPLAIN ANALYZE
SELECT * FROM Oda IGNORE INDEX (uq_oda_numarasi)
WHERE oda_numarasi = @oda_no;

SELECT 'Misafir - indeksli' AS sorgu;
EXPLAIN ANALYZE
SELECT * FROM Misafir FORCE INDEX (uq_email)
WHERE email = @email;

SELECT 'Misafir - indekssiz' AS sorgu;
EXPLAIN ANALYZE
SELECT * FROM Misafir IGNORE INDEX (uq_email)
WHERE email = @email;
