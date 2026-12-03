# China Client (cnclient)

[English](README.md) · [Русский](README-ru.md)

**Minecraft 26.1.2**, **Minecraft 1.21.11** ve **Minecraft 1.21.8** için istemci tarafı Fabric modu — yapılandırılabilir oyun modülleri, render sistemleri, HUD widget'ları ve tamamen özelleştirilebilir bir Click GUI.

![China Client önizleme](https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3)

## Desteklenen sürümler

| | Minecraft 26.1.2 | Minecraft 1.21.11 | Minecraft 1.21.8 |
| --- | --- | --- | --- |
| İstemci sürümü | `2.4.5` | `2.4.5-1.21.11` | `2.4.5-1.21.8` |
| Java | 25 veya üzeri | 21 veya üzeri | 21 veya üzeri |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | `0.155.3+26.1.2` | `0.141.6+1.21.11` | `0.136.1+1.21.8` |
| Ortam | Sadece istemci | Sadece istemci | Sadece istemci |

> **Not:** Minecraft 1.21.11 ve Minecraft 1.21.8 desteği hâlâ aktif geliştirme aşamasındadır. En iyi deneyim için **Minecraft 26.1.2** kullanmanızı öneririz.
>
> **Minecraft 1.21.8 (`cnclient-fabric-2.4.5-1.21.8.jar`) erken geliştirme aşamasındadır. Mixin metod imza uyumsuzluğu (örneğin `FogRendererMixin.setupFog` descriptor uyuşmazlığı) gibi nedenlerle açılmayabilir ve çalışması **garanti edilmez**. Çalışan bir istemci için **Minecraft 26.1.2** veya **1.21.11** kullanın.

Tüm hedefler **tek bir `src/` ağacından** derlenir. Sürüme özel API farkları satır içi korumalarla izole edilmiştir; eski bir kaynak ağacından kod geri getirilmez. Detaylar: [tools/multiversion/README.md](tools/multiversion/README.md) ve [sürüme özel dosya listesi](tools/multiversion/VERSION-SPECIFIC.md).

## Özellikler

- **Özelleştirilebilir Click GUI** — stil, ölçek, animasyon hızı, renkler, sesler ve arayüz dili.
- **Oyun modülleri** — Combat, Movement, Player, Exploit, Render, Misc, Client ve HUD kategorileri.
- **HUD ve görsel özelleştirme** — yapılandırılabilir HUD öğeleri, render seçenekleri, fontlar, renkler ve efektler.
- **Presets ve yapılandırma** — preset kaydetme, yükleme, kopyalama, yeniden adlandırma ve geri yükleme; modül yapılandırmalarını içe/dışa aktarma.
- **Tuş atamaları ve komutlar** — modül tuşlarını yapılandırma ve ayarları oyun içi komut sistemiyle yönetme.
- **Protokol entegrasyonları** — ViaFabricPlus desteği ve Baritone API entegrasyonu.

Click GUI varsayılan olarak **Right Shift** tuşuna bağlıdır. İstemcinin tuş ayarlarından değiştirebilirsin.

## Gereksinimler

1. **Minecraft Java Edition** — 26.1.2, 1.21.11 veya 1.21.8.
2. **Java** — 26.1.2 için 25+, 1.21.11 ve 1.21.8 için 21+.
3. **Fabric Loader 0.18.6 veya üzeri** — tüm sürümler aynı 0.18.x hattını kullanır.
4. **Fabric API** — tablodaki sürüme uygun olanı.

Modun önerdiği isteğe bağlı entegrasyonlar: Baritone, Baritone-Meteor, ViaFabricPlus, Sodium, Lithium, ImmediatelyFast, EntityCulling ve Xaero's Minimap. Hiçbiri açılış için gerekli değildir.

> cnclient sadece istemci modudur. Dedicated sunucuya kurmayın.

## Kurulum

1. Minecraft sürümünüz için Fabric Loader **0.18.6** ile bir Fabric profili oluşturun.
2. Uygun Fabric API'yi kurun.
3. [Son release](../../releases/latest) sayfasından uygun JAR'ı indirin.
4. JAR'ı Minecraft `mods` klasörüne koyun.
5. Fabric profilini başlatın.

| Minecraft | JAR |
| --- | --- |
| 26.1.2 | `cnclient-fabric-2.4.5.jar` |
| 1.21.11 | `cnclient-fabric-2.4.5-1.21.11.jar` |
| 1.21.8 | `cnclient-fabric-2.4.5-1.21.8.jar` |

İsteğe bağlı entegrasyon modları aynı `mods` klasörüne gider. cnclient JAR'ının içindeki kütüphaneler Fabric Loader tarafından yönetilir — elle çıkarmayın.

## Kaynaktan derleme

Git'in kurulu olduğundan emin olun. Gradle wrapper, gereken Gradle dağıtımını ve proje bağımlılıklarını kendisi indirir.

**Windows**

```powershell
git clone https://github.com/tealaxdevelopers/chinaclient.git
cd chinaclient
.\gradlew.bat build
```

**Linux / macOS**

```bash
git clone https://github.com/tealaxdevelopers/chinaclient.git
cd chinaclient
./gradlew build
```

Derlenen mod JAR'ı şu dizine yazılır:

```
build/libs/
```

**Java 25** toolchain'ini kullanın. Sistemde yoksa Gradle bunu otomatik indirebilir.

### Tüm Minecraft sürümlerini birden derleme

Yukarıdaki normal `build` görevi Minecraft 26.1.2'yi hedefler. Aynı kaynak ağacından tüm release JAR'larını üretmek için multiversion script'ini kullanın. **Git**, **Node.js**, Java 21 ve Java 25 gerekir:

```bash
./tools/multiversion/build.sh all
```

Windows'ta Git Bash ile çalıştırın:

```bash
bash tools/multiversion/build.sh all
```

Tüm JAR'lar `release/` dizinine yazılır.

### Geliştirme istemcisini çalıştırma

İsteğe bağlı `runClient` görevi yerel bir Prism Launcher örneğini destekler. `prismMinecraftDir` ve gerekiyorsa `prismAccountsPath` Gradle proje özelliklerini ayarlayın. Normal `build` için Prism Launcher gerekmez.

```powershell
.\gradlew.bat runClient -PprismMinecraftDir="D:/Path/To/Prism/instance/minecraft" -PprismAccountsPath="D:/Path/To/Prism/accounts.json"
```

## Lisans

Bu proje [MIT Lisansı](LICENSE) altında lisanslıdır. İçine paketlenen üçüncü taraf kütüphaneler kendi lisanslarını korur.

## Notlar

- `src/` tüm sürümler için de tek kaynaktır; ikinci bir kaynak ağacı tutulmaz.
- İsteğe bağlı entegrasyonlar istemcinin açılması için gerekli değildir.
- Depo aktif geliştirme altındadır; davranış ve uyumluluk commit'ler arasında değişebilir.
