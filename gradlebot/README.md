# gradlebot

`main` dalına gelen her push'ta cnclient'i derleyip GitHub Releases'e yükleyen otomasyon.

Workflow dosyası GitHub tarafından yalnızca `.github/workflows/` altından okunur:
`.github/workflows/release.yml`. Bu klasör (`gradlebot/`) dokümantasyon ve ileride
eklenecek yardımcı scriptler için.

## Ne zaman çalışır?

Yalnızca jar'ı etkileyen değişikliklerde:

- `src/**`
- `build.gradle`, `settings.gradle`, `gradle.properties`
- `gradle/**`
- `libs/**`
- `.github/workflows/release.yml`

README, AGENTS.md, `gradlebot/` dokümanları gibi değişiklikler release tetiklemez.
Manuel çalıştırma her zaman mümkündür.

## Auto-merge

`.github/workflows/auto-merge.yml`, bir PR'a `automerge` etiketi eklendiğinde çalışır:

- PR `main` dışındaysa, fork'tan geliyorsa veya draft'sa atlar.
- Çakışma (`CONFLICTING`) varsa atlar.
- CI kontrollerini bekler (en fazla 10 dakika); fail varsa merge etmez.
- Başarılıysa squash merge yapar ve branch'i siler.

Manuel: Actions → **Auto-merge approved-label pull requests** → Run workflow → PR numarası.

## Ne yapıyor?

1. `main`'e push gelince Ubuntu runner üzerinde JDK 25 kurulur.
2. `./gradlew build` çalışır; tüm çıktı `build.log` dosyasına yazılır.
3. Build başarılıysa `build/libs/` içindeki `cnclient-fabric-*.jar` ve
   `-sources.jar` dosyaları `gradlebot-output/` klasörüne kopyalanır.
4. Release tag'i ve başlığı **kısa commit SHA'sıdır** (ilk 7 hane).
5. Release notu, o commit'in mesajıdır; altına commit SHA, branch, build durumu ve Java sürümü eklenir.
6. Release'e `cnclient-fabric-*.jar`, `-sources.jar` ve `build.log` yüklenir.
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

Release'teki `cnclient-fabric-*.jar` bir **Fabric client modudur**; SkyMC/Pterodactyl
panelinde `server.jar` olarak çalışmaz. Panelde `tools/pb-bootstrap` ile üretilen
bootstrap kullanılıyorsa client modu `~/.minecraft/mods` klasörüne konur.
