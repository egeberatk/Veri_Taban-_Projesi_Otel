# Otel Rezervasyon ve Konaklama Yönetim Sistemi

2. sınıf Yazılım Mühendisliği Veritabanı Dersi Projesi

- Ege Berat Keskinkaya - 455101
- Yeliz Çevik - 455087

## Projenin amacı

Otel rezervasyonlarını, misafirlerin konaklama ve ödeme işlemlerini, oda durumlarını ve personel işlemlerini tek sistem üzerinden yönetmek.

## Kullanılan teknolojiler

- Java 25, Spring Boot, Maven
- MySQL ve MySQL Workbench
- Spring Data JPA, Spring Security, JWT
- HTML, CSS, JavaScript
- Swagger / OpenAPI

## Proje klasörleri

- `database/`: ER diyagramı ve SQL dosyaları.
- `otel-backend/`: Spring Boot uygulaması.
- `otel-backend/src/main/java/com/otel/backend/`: Entity, Repository, Service ve Controller sınıfları, güvenlik ve yapılandırma.
- `otel-backend/src/main/resources/static/`: Giriş, misafir, resepsiyon ve yönetici ekranları.

## Veritabanı

Veritabanı 13 tablodan oluşur: Kullanici, Misafir, Personel, OdaTipi, Oda, SezonFiyati, Rezervasyon, Konaklama, Odeme, EkHizmet, KonaklamaHizmeti, TemizlikKaydi ve IslemLog.

- `schema.sql`: Tablolar, anahtarlar ve kısıtlar.
- `triggers.sql`: Rezervasyon çakışması, konaklama durum değişiklikleri ve işlem kayıtları.
- `procedures.sql`: Müsait oda sorgulama, konaklama tutarı ve aylık rapor.
- `transactions.sql`: Check-out ve kalan ödemenin aynı işlemde kaydedilmesi.
- `views.sql`: Günlük giriş-çıkış ve oda durumları.
- `indexes.sql`: Sorgular için indeksler.
- `sample_data.sql`: Örnek oda, misafir ve rezervasyon verileri.

## Kurulum

### 1. Veritabanını hazırlama

MySQL sunucusunu başlatın. MySQL Workbench üzerinden `database` klasöründeki SQL dosyalarını aşağıdaki sırayla açıp tamamını çalıştırın:

1. `schema.sql`
2. `triggers.sql`
3. `procedures.sql`
4. `views.sql`
5. `transactions.sql`
6. `indexes.sql`
7. `sample_data.sql` (örnek veriler için)

Varsayılan veritabanı adı `OtelDB_SQL_TEST` ve portu `3306`'dır. Bu adımlar yeni, boş bir veritabanı kurulumu içindir. Veritabanı ve örnek veriler daha önce kurulduysa aynı dosyaları tekrar çalıştırmayın. Mevcut kullanıcı ve rezervasyon kayıtlarını silmeye gerek yoktur.

### 2. Uygulamayı başlatma

Bilgisayarda Java 25 JDK ve MySQL kurulu olmalıdır. Proje kök klasöründen terminal ile `otel-backend` klasörüne geçin.

**Windows (PowerShell):**

```powershell
cd otel-backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL sifrenizi girin"
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
.\mvnw.cmd spring-boot:run
```

**macOS / Linux (terminal):**

```bash
cd otel-backend
export DB_USERNAME=root
printf "MySQL sifrenizi girin: "
read -rs DB_PASSWORD
printf '\n'
export DB_PASSWORD
export JWT_SECRET="$(openssl rand -base64 32)"
bash mvnw spring-boot:run
```

MySQL kullanıcı adınız farklıysa `DB_USERNAME` değerini değiştirin. Bağlantı adresi gerekirse `DB_URL` ortam değişkeninden değiştirilebilir. MySQL şifresi ve JWT anahtarı GitHub'a yüklenmemelidir.

İlk çalıştırmada Maven gerekli bağımlılıkları internet üzerinden indirebilir. Spring Boot başladıktan sonra:

- Uygulama: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html

### 3. Kullanıcı hesapları

Giriş ve kayıt ekranı bütün roller için ortaktır. Kayıt ekranından yeni hesap oluşturulduğunda kullanıcıya MISAFIR rolü verilir.

İlk yönetici hesabı için kayıt ekranından ayrı bir hesap oluşturun. Ardından kendi yerel veritabanınızda aşağıdaki sorguyu, oluşturduğunuz hesabın e-posta adresiyle çalıştırın:

```sql
USE OtelDB_SQL_TEST;

UPDATE Kullanici
SET rol = 'YONETICI'
WHERE email = 'yonetici@example.com';
```

Yönetici hesabıyla giriş yaptıktan sonra Kullanıcı yetkileri menüsünden diğer hesaplara RESEPSIYON rolü verilebilir. Kullanıcı hesapları ile personel kayıtları ayrı yönetilir.

## Kullanıcı panelleri

| İşlem | Misafir | Resepsiyon | Yönetici |
| --- | --- | --- | --- |
| Oda arama, kendi rezervasyonunu oluşturma ve iptal etme | Evet | - | - |
| Misafir ve rezervasyon işlemleri | - | Evet | Evet |
| Check-in, check-out, ödeme, ek hizmet ve temizlik | - | Evet | Evet |
| Oda tipi, oda, sezon fiyatı, personel ve kullanıcı yönetimi | - | - | Evet |
| Aylık rapor ve işlem kayıtları | - | - | Evet |

## Uygulama akışı

1. Misafir giriş yapıp tarih aralığına göre müsait oda arar.
2. Seçtiği oda için fiyatı görür ve rezervasyon isteği oluşturur.
3. Resepsiyon rezervasyonu onaylar ve giriş tarihinde check-in yapar.
4. Konaklama sırasında ek hizmetler ve ödemeler kaydedilebilir.
5. Check-out işleminde kalan ödeme hesaplanır ve oda temizlik durumuna geçer.
6. Temizlik tamamlandığında oda tekrar boş durumuna gelir.
7. Yönetici aylık gelir, doluluk ve oda durumlarını görüntüleyebilir.

Ödeme işlemleri ders projesi kapsamında veritabanına ödeme kaydı olarak işlenir. Gerçek bir banka veya ödeme altyapısı kullanılmamaktadır.

## Örnek kullanım

Örnek verilerde kurulum tarihinden sonraki ilk haftalarda rezervasyonlar bulunur. Müsait oda aramak için daha ileri bir tarih seçilebilir. Check-in denemesinde ise bugünün tarih aralığında bulunan onaylı rezervasyonlar kullanılabilir.

JWT anahtarı değiştirilirse önceki oturumlar geçersiz olur ve yeniden giriş yapılması gerekir.
