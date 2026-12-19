USE OtelDB_SQL_TEST;
DROP PROCEDURE IF EXISTS sp_ornek_veri;
DELIMITER $$
CREATE PROCEDURE sp_ornek_veri()
BEGIN
 DECLARE i INT DEFAULT 1; DECLARE v_oda INT; DECLARE v_misafir INT; DECLARE v_giris DATE;
 DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
 START TRANSACTION;
 IF EXISTS(SELECT 1 FROM Oda) OR EXISTS(SELECT 1 FROM Misafir) OR EXISTS(SELECT 1 FROM OdaTipi) THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Ornek veri icin bos test semasi kullanin'; END IF;
 INSERT INTO OdaTipi(tip_adi,kapasite) VALUES('Tek Kisilik',1),('Cift Kisilik',2),('Suit',3);
 INSERT INTO SezonFiyati(oda_tipi_id,sezon_adi,baslangic_tarihi,bitis_tarihi,gecelik_fiyat)
 SELECT oda_tipi_id,'Standart',CURRENT_DATE-INTERVAL 1 YEAR,CURRENT_DATE+INTERVAL 1 YEAR,1000+500*kapasite FROM OdaTipi;
 WHILE i<=20 DO
  INSERT INTO Oda(oda_numarasi,oda_tipi_id,kat) SELECT CONCAT('D',LPAD(i,3,'0')),oda_tipi_id,1+FLOOR((i-1)/10) FROM OdaTipi WHERE tip_adi=ELT(1+MOD(i-1,3),'Tek Kisilik','Cift Kisilik','Suit');
  SET i=i+1;
 END WHILE;
 SET i=1;
 WHILE i<=50 DO
  INSERT INTO Misafir(ad,soyad,email) VALUES(CONCAT('Misafir',i),'Ornek',CONCAT('misafir',i,'@example.test'));
  SET i=i+1;
 END WHILE;
 SET i=0;
 WHILE i<200 DO
  SELECT oda_id INTO v_oda FROM Oda WHERE oda_numarasi=CONCAT('D',LPAD(1+MOD(i,20),3,'0'));
  SELECT misafir_id INTO v_misafir FROM Misafir WHERE email=CONCAT('misafir',1+MOD(i,50),'@example.test');
  SET v_giris=DATE_ADD(CURRENT_DATE,INTERVAL (3*FLOOR(i/20)) DAY);
  INSERT INTO Rezervasyon(misafir_id,oda_id,giris_tarihi,cikis_tarihi,durum) VALUES(v_misafir,v_oda,v_giris,DATE_ADD(v_giris,INTERVAL 2 DAY),'onaylandi');
  SET i=i+1;
 END WHILE;
 INSERT INTO EkHizmet(hizmet_adi,ucret,durum) VALUES('Kahvalti',250,'aktif'),('Otopark',100,'aktif');
 INSERT INTO Personel(ad,soyad,gorev,ise_baslama_tarihi) VALUES('Ornek','Personel','Temizlik',CURRENT_DATE);
 COMMIT;
END$$
DELIMITER ;
CALL sp_ornek_veri();
DROP PROCEDURE sp_ornek_veri;
SELECT (SELECT COUNT(*) FROM Oda) AS oda,(SELECT COUNT(*) FROM Misafir) AS misafir,(SELECT COUNT(*) FROM Rezervasyon) AS rezervasyon;
