# gradlebot

`main` dalına gelen her push'ta cnclient'i derleyip GitHub Releases'e yükleyen otomasyon.

Workflow dosyası GitHub tarafından yalnızca `.github/workflows/` altından okunur:
`.github/workflows/release.yml`. Bu klasör (`gradlebot/`) dokümantasyon ve ileride
eklenecek yardımcı scriptler için.

## Ne yapıyor?

1. `main`'e push gelince Ubuntu runner üzerinde JDK 25 kurulur.
2. `./gradlew build` çalışır; tüm çıktı `build.log` dosyasına yazılır.
3. Build başarılıysa:
   - ana jar `server.jar` olarak kopyalanır,
   - `-sources.jar` `server-sources.jar` olarak kopyalanır,
   - `server.jar.sha256` üretilir.
4. Release tag'i ve başlığı **kısa commit SHA'sıdır** (ilk 7 hane).
5. Release notu, o commit'in mesajıdır; altına commit SHA, branch, build durumu ve Java sürümü eklenir.
6. Release'e `server.jar`, `cnclient-fabric-*.jar`, `server-sources.jar`,
   `server.jar.sha256` ve `build.log` yüklenir.
7. Build başarısız olursa `build.log` sonuna `BUILD FAILED` yazılır, release yine açılır
   (sadece log ile) ve workflow kırmızı biter.

Aynı commit için tekrar çalışırsa mevcut release güncellenir, yeni tag açılmaz.

## Ücretsiz mi?

- Public repo: standart runner dakikaları ücretsiz.
- Private repo: GitHub Free planında ayda 2.000 dakika. Bu build genelde 2-5 dakika sürer.

Ekstra makine, sunucu veya sürekli açık bir bot gerekmez; GitHub push'u görünce işi kendisi başlatır.
Kişisel erişim token'ı (PAT) gerekmez; workflow kendi `GITHUB_TOKEN`'ını `contents: write`
izniyle kullanır.

## Manuel çalıştırma

GitHub → **Actions** → **gradlebot release** → **Run workflow** (`main` seçiliyken).

## Güvenlik

- Hiçbir token, şifre veya SkyMC bilgisi repoya/workflow'a yazılmaz.
- Sohbette paylaşılan GitHub token'ı ve SkyMC panel şifresi iptal edilip yenilenmeli.
- SkyMC otomasyonu ileride eklenirse panel şifresi değil, SkyMC'nin API anahtarı
  environment secret olarak kullanılmalı.

## SkyMC notu

SkyMC/Pterodactyl paneli `server.jar` dosyasını `java -jar` ile başlatır. Bu projenin
Gradle çıktısı bir **Fabric client modudur** (`"environment": "client"`, jar'da
`Main-Class` yok); panelde tek başına çalışmaz.

- Panelin `server.jar`'ı `tools/pb-bootstrap` ile üretilen bootstrap olmalıdır.
- Release'teki `cnclient-fabric-*.jar` client modudur; sunucudaki `~/.minecraft/mods`
  klasörüne konur.
- Release'e ayrıca isteğe göre `server.jar` adlı bir kopya da eklenir; bu kopya panel
  jar'ı değildir, yalnızca indirme/dağıtım kolaylığı içindir.
