USE OtelDB_SQL_TEST;
DELIMITER $$
CREATE PROCEDURE sp_checkout(IN p_konaklama INT, IN p_yontem VARCHAR(30))
BEGIN
 DECLARE v_rez INT; DECLARE v_cikis DATETIME; DECLARE v_giris DATETIME; DECLARE v_toplam DECIMAL(14,2); DECLARE v_odenen DECIMAL(14,2);
 DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
 START TRANSACTION;
 SELECT rezervasyon_id,gercek_giris,gercek_cikis INTO v_rez,v_giris,v_cikis FROM Konaklama WHERE konaklama_id=p_konaklama FOR UPDATE;
 IF v_rez IS NULL OR v_cikis IS NOT NULL OR v_giris>NOW() THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Aktif konaklama bulunamadi'; END IF;
 CALL sp_konaklama_tutari(v_rez,v_toplam);
 SELECT COALESCE(SUM(tutar),0) INTO v_odenen FROM Odeme WHERE rezervasyon_id=v_rez AND durum='basarili';
 IF v_odenen>v_toplam THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Fazla odeme var'; END IF;
 UPDATE Konaklama SET gercek_cikis=NOW(),durum='tamamlandi' WHERE konaklama_id=p_konaklama;
 IF p_yontem IS NULL OR p_yontem NOT IN ('nakit','kart','havale') THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Gecersiz odeme yontemi'; END IF;
 IF v_toplam>v_odenen THEN
  INSERT INTO Odeme(rezervasyon_id,tutar,odeme_tarihi,odeme_yontemi,durum) VALUES(v_rez,v_toplam-v_odenen,NOW(),p_yontem,'basarili');
 END IF;
 COMMIT;
 SELECT p_konaklama AS konaklama_id,v_toplam AS toplam,v_toplam-v_odenen AS yeni_odeme;
END$$
DELIMITER ;
