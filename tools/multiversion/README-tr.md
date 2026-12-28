# Tek Kaynaklı Çok Sürümlü Derleme

[English](README.md) · [Русский](README-ru.md) · [Polish](README-pl.md)

Tek bir asıl kaynak ağacı var: `src/`. Hem Minecraft 26.1.2 hem Minecraft
1.21.11 ondan derlenir. Eski kaynak ağaçları geri getirilmez ve hiçbir modül
sürüm başına kopyalanmaz.

## Kullanım

```bash
./tools/multiversion/build.sh all        # altı sürümün tümü
./tools/multiversion/build.sh 26.1.2
./tools/multiversion/build.sh 26.1
./tools/multiversion/build.sh 26.2
./tools/multiversion/build.sh 1.21.11
./tools/multiversion/build.sh 1.21.8
./tools/multiversion/build.sh 1.21.5   # kütüphane ister, bkz. config/1.21.5/libs/README.txt
```

`all` birden fazla sürümü aynı anda derler (yaklaşık 4 GB RAM başına bir).
`CN_JOBS=<n>` ile sayıyı seçebilirsin; `CN_JOBS=1` sürümleri canlı çıktıyla tek tek
derler. Sürüm başına loglar `work/logs/` altına yazılır.

Windows'ta Git Bash kullanın (Git for Windows ile gelir): `bash tools/multiversion/build.sh all`. Linux, WSL veya ikinci bir makine gerekmez.

Her derleme, derlenmiş mixin'leri o sürümün gerçek Minecraft jar'ına karşı
doğrular (`MultiversionTool.java verify-mixins`): her
`@Shadow`/`@Accessor`/`@Invoker` üyesi ve her injector `method = "..."`
referansı, mixin'in uygulandığı sınıfta bulunmalıdır; bir sınıfı hedefleyen
arayüz mixin'i yalnızca `@Accessor`/`@Invoker` metotları tanımlayabilir (aksi
halde Mixin istemciyi durdurur). Bunların hiçbiri derleme sırasında hata
vermez: eksik bir shadow veya accessor olmayan bir arayüz mixin'i, mixin
yüklenirken istemciyi çökertir; eksik bir injector hedefi ise yalnızca hook'u
devre dışı bırakır (`defaultRequire` 0'dır). Bu yüzden derleme sırasında
denetlenirler: eksik shadow ve geçersiz arayüz mixin'i derlemeyi başarısız
kılar, eksik injector hedefleri uyarı olarak yazdırılır.

Ardından `MixinInjectorCheck.java` derlenmiş injector'ları denetler: hedef metot,
`@At` komutu ve handler parametreleri o sürümün bytecode'uyla uyuşmalıdır, aksi
halde derleme başarısız olur (`require = 0` kancaları atlanır).

Worktree destekli Git ve JDK 25 araç zinciri gerekir (Gradle 9 ve Loom onun
üzerinde çalışır; çok sürüm aracı düz Java olduğu için Node.js gerekmez).
Üretilen jar'ları incelemek için `unzip` kullanılır. 1.21.11 derlemesini
başlatmak için JDK 21 kullanılır; bytecode'u Java 21'i hedefler. Gradle wrapper,
Gradle'ı ve bağımlılıkları indirir; `settings.gradle` içindeki Foojay
çözümleyici eksik JDK'ları indirir. `JAVA_21_HOME` / `JAVA_25_HOME` derleme
başına JDK'yı değiştirir; `GRADLE_USER_HOME` ortak bir Gradle önbelleği seçer.

## Sürüm farkları nasıl gösterilir

`src/`, bir Minecraft API'sinin gerçekten farklı olduğu yerlerde satır düzeyinde
koşullar içerir:

```java
//#if MC_1_21_11          // 1.21.11 + 1.21.8 + 1.21.5 (eski 1.21.x ailesi)
net.minecraft.client.GuiMessageTag tag = ...;
//#else
net.minecraft.client.multiplayer.chat.GuiMessageTag tag = ...;
//#endif
```

1.21.8 ve 1.21.5'i etkileyen bir fark eski dalın içine yerleştirilir
(`MC_1_21_8`); yalnızca 1.21.5'i etkileyen `MC_1_21_5` kullanır:

```java
//#if MC_1_21_8
legacy1218OnlyCall();
//#else
legacy111Call();
//#endif
```

26.x ailesi de aynı şekilde çalışır. `MC_26_1_2`, ortak kaynağın zaten
kullandığı aile koşuludur: 26.1, 26.1.2 ve 26.2'yi kapsar (26.1.2, 26.1'in bir
yamasıdır ve 26.2 için henüz yerelde doğrulanmış bir API farkı yoktur).
`MC_26_1` yalnızca 26.1'e, `MC_26_2` yalnızca 26.2'ye daraltır:

```java
//#if MC_26_2
release262OnlyCall();
//#else
sharedBy261And262();
//#endif
```

`MultiversionTool.java` bir varyantı geçici bir worktree'ye çıkarır. Depodaki
kaynağa asla yazmaz. Değişmeyen dosyalar iki hedef için de aynı baytlardan
derlenir.

Yalnızca kaynak koşuluyla ifade edilemeyen dosyalar `config/1.21.11/`,
`config/1.21.8/`, `config/1.21.5/`, `config/26.1/` ve `config/26.2/` altında
durur:

- `build.gradle`, `gradle.properties`, `settings.gradle`, wrapper ayarları:
  farklı Minecraft/Fabric API sürümleri, mapping'ler, Loom eklentisi ve araç
  zinciri sürüm düzeyi.
- `libs/`: sürüme özel bağımlılık jar'ları.
- `resources/`: `fabric.mod.json`, `cnclient.mixins.json`,
  `cnclient.accesswidener`, dil dosyaları ve bir shader. JSON koşul
  içeremediği için bunlar gerçekten farklı olan asgari metadata/kaynaklardır.

`config/26.1.2/` gerekmez: depo kökündeki dosyalar zaten 26.1.2
yapılandırmasıdır. `config/26.1/` ve `config/26.2/` yalnızca ondan gerçekten
farklı olan dosyaları taşır (gradle metadata ve `fabric.mod.json`); ön işlenmiş
kaynakları 26.1.2 ile aynı olduğu için üzerine kaynak kopyalanmaz.

## Değişiklik ekleme

- **Ortak kod:** `src/` içinde bir kez düzenleyin.
- **Sürüme özel API farkı:** ortak dosyada yalnızca etkilenen satırların
  etrafına koşul ekleyin. İki dal aynı dosyada durur, böylece bir modülün,
  sistemin veya yardımcının tek bir implementasyonu olur.
- **Yalnızca bir sürüme ait özellik:** dosyanın tamamını koşula alın ve aynı
  kaynak ağacında tutun.
- **Derleme metadata'sı:** ilgili `config/<version>/` dosyasını düzenleyin.

Koşullar iç içe olabilir; iç blok yalnızca tüm dış dallar etkinse üretilir.
Dengesiz veya yinelenen koşul işaretleri, sessizce bozuk bir kaynak kopyası
üretmek yerine dosya:satır hatasıyla durur.

Çıktıların tümü `release/` klasörüne yazılır:

- `cnclient-fabric-2.4.5.jar` (26.1.2)
- `cnclient-fabric-2.4.5-26.1.jar` (26.1)
- `cnclient-fabric-2.4.5-26.2.jar` (26.2)
- `cnclient-fabric-2.4.5-1.21.11.jar` (1.21.11)
- `cnclient-fabric-2.4.5-1.21.8.jar` (1.21.8)
- `cnclient-fabric-2.4.5-1.21.5.jar` (1.21.5)
