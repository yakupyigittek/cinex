# CineX

CineX, film ve seans seçimi, koltuk rezervasyonu ve örnek ödeme akışı sunan bir sinema bilet uygulamasıdır.

## Ekran görüntüleri

| Film seçimi | Koltuk seçimi | Ödeme |
|---|---|---|
| ![Film seçimi](screenshots/Ekran%20g%C3%B6r%C3%BCnt%C3%BCs%C3%BC%202026-12-24%20170929.png) | ![Koltuk seçimi](screenshots/Ekran%20g%C3%B6r%C3%BCnt%C3%BCs%C3%BC%202026-12-24%20171007.png) | ![Ödeme ekranı](screenshots/Ekran%20g%C3%B6r%C3%BCnt%C3%BCs%C3%BC%202026-12-24%20171018.png) |

## Özellikler

- Film ve seans bilgilerini görüntüleme
- Koltuk seçimi ve rezervasyon özeti
- Nakit, kredi kartı ve dijital cüzdan için örnek ödeme akışı
- İletişim formu
- SQLite üzerinde rezervasyon ve uygulama verilerinin saklanması

> Ödeme akışı demo amaçlıdır; gerçek ödeme sağlayıcısına bağlanmaz.

## Kullanılan teknolojiler

| Alan | Teknolojiler |
|---|---|
| Backend | Java 17, Spring Boot 3.4, Spring MVC, Spring Data JPA, Hibernate |
| Veritabanı | SQLite |
| Arayüz | HTML, CSS, JavaScript |
| Build ve bağımlılık yönetimi | Maven Wrapper |
| Birim testleri | JUnit 5, Mockito |
| Kod kapsamı | JaCoCo |
| Konteyner | Docker, Docker Compose |
| CI/CD | Jenkins Declarative Pipeline |
| UI test altyapısı | Selenium WebDriver |

Jenkins ve Selenium UI testleri geliştirme sürecinde kullanılır. Jenkinsfile ve kararsız entegrasyon/UI testleri, public kopyaya dahil edilmemiştir. Birim testleri public sürümde yer alır.

## Gereksinimler

- JDK 17
- Windows için PowerShell veya macOS/Linux için Bash

Maven Wrapper, Maven'ı proje için otomatik olarak kullanır.

## Yerel ortamda çalıştırma

Depoyu klonlayıp proje dizinine geçtikten sonra:

```powershell
New-Item -ItemType Directory -Force data
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

Uygulamaya [http://localhost:8081](http://localhost:8081) adresinden erişilebilir. Uygulama SQLite veritabanını `data/cinex.db` konumunda oluşturur/kullanır.

## Birim testlerini çalıştırma

Entegrasyon ve Selenium UI testlerinden bağımsız olarak birim testlerini çalıştırmak için:

```powershell
.\mvnw.cmd test "-Dtest=BookingServiceTest,PaymentServiceTest,CashAdapterTest,CreditCardAdapterTest,DigitalWalletAdapterTest,PricingStrategyTest,PriceCalculatorDecoratorTest"
```

macOS/Linux'ta wrapper komutu `./mvnw` şeklindedir.

## Docker

Proje, uygulamayı konteyner olarak çalıştırmak için `Dockerfile` ve `docker-compose.yml` içerir. Compose yapılandırması uygulamayı host üzerinde 8081 portundan sunar ve SQLite verisini kalıcı Docker volume'ünde saklar.

## Proje yapısı

- `src/main/java`: Spring Boot uygulaması, API controller'ları, servisler ve veri erişim katmanı
- `src/main/resources/static`: HTML, CSS, JavaScript ve görseller
- `src/main/resources/templates`: Sunucu tarafından sunulan sayfalar
- `src/test/java`: Birim testleri ve geliştirme test kaynakları
- `screenshots`: README'de kullanılan ekran görüntüleri
