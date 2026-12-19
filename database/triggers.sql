USE OtelDB_SQL_TEST;
DELIMITER $$
CREATE PROCEDURE sp_rezervasyon_kontrol(IN p_rez INT, IN p_oda INT, IN p_giris DATE, IN p_cikis DATE, IN p_durum VARCHAR(20))
BEGIN
 DECLARE v_oda INT DEFAULT NULL;
 DECLARE v_cakisma INT DEFAULT 0;
 IF p_durum IS NULL OR p_durum NOT IN ('iptal','beklemede','onaylandi','konakliyor','tamamlandi') THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Gecersiz rezervasyon durumu';
 END IF;
 IF p_giris IS NULL OR p_cikis IS NULL OR p_cikis <= p_giris OR DATEDIFF(p_cikis,p_giris)>366 THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Gecersiz tarih araligi';
 END IF;
 SELECT oda_id INTO v_oda FROM Oda WHERE oda_id=p_oda FOR UPDATE;
 IF v_oda IS NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Oda bulunamadi'; END IF;
 IF p_durum <> 'iptal' THEN
  SELECT COUNT(*) INTO v_cakisma FROM Rezervasyon
   WHERE oda_id=p_oda AND durum<>'iptal'
   AND (p_rez IS NULL OR rezervasyon_id<>p_rez)
   AND giris_tarihi<p_cikis AND cikis_tarihi>p_giris;
  IF v_cakisma>0 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Oda bu tarihlerde zaten rezerve'; END IF;
 END IF;
END$$
CREATE TRIGGER trg_rezervasyon_kontrol_insert BEFORE INSERT ON Rezervasyon FOR EACH ROW
 CALL sp_rezervasyon_kontrol(NULL,NEW.oda_id,NEW.giris_tarihi,NEW.cikis_tarihi,NEW.durum)$$
CREATE TRIGGER trg_rezervasyon_kontrol_update BEFORE UPDATE ON Rezervasyon FOR EACH ROW
BEGIN
 IF NOT (OLD.oda_id <=> NEW.oda_id AND OLD.giris_tarihi <=> NEW.giris_tarihi AND OLD.cikis_tarihi <=> NEW.cikis_tarihi AND OLD.durum <=> NEW.durum) THEN
  CALL sp_rezervasyon_kontrol(OLD.rezervasyon_id,NEW.oda_id,NEW.giris_tarihi,NEW.cikis_tarihi,NEW.durum);
 END IF;
END$$
CREATE TRIGGER trg_rezervasyon_insert AFTER INSERT ON Rezervasyon FOR EACH ROW
BEGIN

 INSERT INTO IslemLog(tablo_adi,kayit_id,islem_tipi,yeni_deger)
 VALUES('Rezervasyon',NEW.rezervasyon_id,'INSERT',JSON_OBJECT('oda_id',NEW.oda_id,'giris',NEW.giris_tarihi,'cikis',NEW.cikis_tarihi,'durum',NEW.durum));
END$$
CREATE TRIGGER trg_rezervasyon_update AFTER UPDATE ON Rezervasyon FOR EACH ROW
BEGIN
 INSERT INTO IslemLog(tablo_adi,kayit_id,islem_tipi,eski_deger,yeni_deger)
 VALUES('Rezervasyon',NEW.rezervasyon_id,'UPDATE',JSON_OBJECT('oda',OLD.oda_id,'giris',OLD.giris_tarihi,'cikis',OLD.cikis_tarihi,'durum',OLD.durum),JSON_OBJECT('oda',NEW.oda_id,'giris',NEW.giris_tarihi,'cikis',NEW.cikis_tarihi,'durum',NEW.durum));
END$$
CREATE TRIGGER trg_rezervasyon_delete AFTER DELETE ON Rezervasyon FOR EACH ROW
 INSERT INTO IslemLog(tablo_adi,kayit_id,islem_tipi,eski_deger) VALUES('Rezervasyon',OLD.rezervasyon_id,'DELETE',JSON_OBJECT('oda',OLD.oda_id,'durum',OLD.durum))$$
CREATE TRIGGER trg_konaklama_insert BEFORE INSERT ON Konaklama FOR EACH ROW
BEGIN
 DECLARE v_oda INT; DECLARE v_durum VARCHAR(20); DECLARE v_rez VARCHAR(20); DECLARE v_giris DATE; DECLARE v_cikis DATE;
 SELECT oda_id,durum,giris_tarihi,cikis_tarihi INTO v_oda,v_rez,v_giris,v_cikis FROM Rezervasyon WHERE rezervasyon_id=NEW.rezervasyon_id FOR UPDATE;
 SELECT durum INTO v_durum FROM Oda WHERE oda_id=v_oda FOR UPDATE;
 IF v_oda IS NULL OR v_rez <> 'onaylandi' OR v_durum <> 'bos' OR NEW.gercek_cikis IS NOT NULL OR NEW.durum <> 'aktif' OR DATE(NEW.gercek_giris)<v_giris OR DATE(NEW.gercek_giris)>=v_cikis THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Check-in kosullari saglanmadi';
 END IF;
 UPDATE Oda SET durum='dolu' WHERE oda_id=v_oda;
 UPDATE Rezervasyon SET durum='konakliyor' WHERE rezervasyon_id=NEW.rezervasyon_id;
END$$
CREATE TRIGGER trg_konaklama_update BEFORE UPDATE ON Konaklama FOR EACH ROW
BEGIN
 IF NEW.rezervasyon_id<>OLD.rezervasyon_id OR NEW.gercek_giris<>OLD.gercek_giris OR (OLD.gercek_cikis IS NOT NULL AND NOT (NEW.gercek_cikis <=> OLD.gercek_cikis)) THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Konaklama gecmisi degistirilemez';
 END IF;
 IF OLD.gercek_cikis IS NULL AND NEW.gercek_cikis IS NOT NULL THEN
  IF NEW.durum <> 'tamamlandi' THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Check-out durumu tamamlandi olmali'; END IF;
  UPDATE Oda o JOIN Rezervasyon r ON r.oda_id=o.oda_id SET o.durum='temizlikte' WHERE r.rezervasyon_id=NEW.rezervasyon_id;
  UPDATE Rezervasyon SET durum='tamamlandi' WHERE rezervasyon_id=NEW.rezervasyon_id;
 END IF;
END$$
CREATE TRIGGER trg_odeme_insert AFTER INSERT ON Odeme FOR EACH ROW
 INSERT INTO IslemLog(tablo_adi,kayit_id,islem_tipi,yeni_deger) VALUES('Odeme',NEW.odeme_id,'INSERT',JSON_OBJECT('tutar',NEW.tutar,'durum',NEW.durum))$$
CREATE TRIGGER trg_odeme_update AFTER UPDATE ON Odeme FOR EACH ROW
 INSERT INTO IslemLog(tablo_adi,kayit_id,islem_tipi,eski_deger,yeni_deger) VALUES('Odeme',NEW.odeme_id,'UPDATE',JSON_OBJECT('tutar',OLD.tutar,'durum',OLD.durum),JSON_OBJECT('tutar',NEW.tutar,'durum',NEW.durum))$$
CREATE TRIGGER trg_odeme_delete AFTER DELETE ON Odeme FOR EACH ROW
 INSERT INTO IslemLog(tablo_adi,kayit_id,islem_tipi,eski_deger) VALUES('Odeme',OLD.odeme_id,'DELETE',JSON_OBJECT('tutar',OLD.tutar,'durum',OLD.durum))$$
DELIMITER ;
