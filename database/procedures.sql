USE OtelDB_SQL_TEST;
DELIMITER $$
CREATE PROCEDURE sp_bos_odalar(IN p_giris DATE, IN p_cikis DATE, IN p_tip INT)
BEGIN
 IF p_giris IS NULL OR p_cikis IS NULL OR p_cikis<=p_giris OR DATEDIFF(p_cikis,p_giris)>366 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Gecersiz tarih'; END IF;
 SELECT o.oda_id,o.oda_numarasi,o.oda_tipi_id,o.kat,o.durum,t.tip_adi,t.kapasite
 FROM Oda o JOIN OdaTipi t ON t.oda_tipi_id=o.oda_tipi_id
 WHERE (p_tip IS NULL OR o.oda_tipi_id=p_tip) AND o.durum<>'bakimda'
 AND NOT EXISTS(SELECT 1 FROM Rezervasyon r WHERE r.oda_id=o.oda_id AND r.durum<>'iptal' AND r.giris_tarihi<p_cikis AND r.cikis_tarihi>p_giris)
 AND (p_giris>CURRENT_DATE OR o.durum='bos') ORDER BY o.oda_numarasi;
END$$
CREATE PROCEDURE sp_konaklama_tutari(IN p_rez INT, OUT p_toplam DECIMAL(14,2))
BEGIN
 DECLARE v_gece DATE; DECLARE v_cikis DATE; DECLARE v_tip INT; DECLARE v_adet INT; DECLARE v_fiyat DECIMAL(10,2); DECLARE v_ek DECIMAL(14,2);
 SELECT r.giris_tarihi,r.cikis_tarihi,o.oda_tipi_id INTO v_gece,v_cikis,v_tip FROM Rezervasyon r JOIN Oda o ON o.oda_id=r.oda_id WHERE r.rezervasyon_id=p_rez;
 IF v_tip IS NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Rezervasyon bulunamadi'; END IF;
 SET p_toplam=0;
 WHILE v_gece<v_cikis DO
  SELECT COUNT(*),MAX(gecelik_fiyat) INTO v_adet,v_fiyat FROM SezonFiyati WHERE oda_tipi_id=v_tip AND baslangic_tarihi<=v_gece AND bitis_tarihi>v_gece;
  IF v_adet<>1 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Gece icin sezon fiyati eksik veya cakismali'; END IF;
  SET p_toplam=p_toplam+v_fiyat;
  SET v_gece=DATE_ADD(v_gece,INTERVAL 1 DAY);
 END WHILE;
 SELECT COALESCE(SUM(h.adet*h.birim_fiyat),0) INTO v_ek FROM Konaklama k JOIN KonaklamaHizmeti h ON h.konaklama_id=k.konaklama_id WHERE k.rezervasyon_id=p_rez;
 SET p_toplam=p_toplam+v_ek;
END$$
CREATE PROCEDURE sp_aylik_rapor(IN p_yil INT, IN p_ay INT)
BEGIN
 DECLARE v_bas DATE; DECLARE v_son DATE; DECLARE v_kapasite INT; DECLARE v_dolu INT; DECLARE v_gelir DECIMAL(14,2);
 IF p_yil IS NULL OR p_ay IS NULL OR p_yil NOT BETWEEN 1000 AND 9998 OR p_ay NOT BETWEEN 1 AND 12 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Gecersiz ay/yil'; END IF;
 SET v_bas=STR_TO_DATE(CONCAT(p_yil,'-',LPAD(p_ay,2,'0'),'-01'),'%Y-%m-%d'); SET v_son=DATE_ADD(v_bas,INTERVAL 1 MONTH);
 SELECT COUNT(*)*DATEDIFF(v_son,v_bas) INTO v_kapasite FROM Oda;
 SELECT COALESCE(SUM(DATEDIFF(LEAST(r.cikis_tarihi,v_son),GREATEST(r.giris_tarihi,v_bas))),0) INTO v_dolu FROM Rezervasyon r WHERE r.giris_tarihi<v_son AND r.cikis_tarihi>v_bas AND r.durum IN ('onaylandi','konakliyor','tamamlandi');
 SELECT COALESCE(SUM(tutar),0) INTO v_gelir FROM Odeme WHERE durum='basarili' AND odeme_tarihi>=v_bas AND odeme_tarihi<v_son;
 SELECT p_yil AS yil,p_ay AS ay,v_dolu AS rezerve_gece,v_kapasite AS toplam_oda_gece,COALESCE(ROUND(100.0*v_dolu/NULLIF(v_kapasite,0),2),0) AS doluluk_orani,v_gelir AS gelir;
END$$
DELIMITER ;
