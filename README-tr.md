# China Client (cnclient)

[English](README.md) · [Русский](README-ru.md)

Topluluğumuza katıl! https://discord.gg/rS8XsYKway

**Minecraft 26.1.2**, **Minecraft 1.21.11** ve **Minecraft 1.21.8** için istemci tarafı Fabric modu — yapılandırılabilir oyun modülleri, render sistemleri, HUD widget'ları ve tamamen özelleştirilebilir bir Click GUI.

![China Client önizleme](https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3)

## Desteklenen sürümler

### Kararlı

| | Minecraft 26.1.2 | Minecraft 1.21.11 | Minecraft 1.21.8 |
| --- | --- | --- | --- |
| İstemci sürümü | `2.4.5` | `2.4.5-1.21.11` | `2.4.5-1.21.8` |
| Java | 25 veya üzeri | 21 veya üzeri | 21 veya üzeri |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | `0.155.3+26.1.2` | `0.141.6+1.21.11` | `0.136.1+1.21.8` |
| Ortam | Sadece istemci | Sadece istemci | Sadece istemci |

> **Notlar:** **26.1.2** birincil hedeftir ve önerilen sürümdür. **1.21.11** ve **1.21.8** eski 1.21.x hattını paylaşır; yeni özellikler önce 26.x'e gelir, bu yüzden bazı render efektleri orada farklı davranabilir.

### Deneysel / beta

| | Minecraft 26.1 | Minecraft 26.2 | Minecraft 1.21.5 |
| --- | --- | --- | --- |
| İstemci sürümü | `2.4.5-26.1` | `2.4.5-26.2` | `2.4.5-1.21.5` |
| Java | 25 veya üzeri | 25 veya üzeri | 21 veya üzeri |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | 26.1 sürümüyle eşleşen | 26.2 sürümüyle eşleşen | 1.21.5 sürümüyle eşleşen |
| Ortam | Sadece istemci | Sadece istemci | Sadece istemci |
| Durum | Deneysel | Deneysel | Erken geliştirme |

> **Olabilecek problemler:**
> - **26.1** - 26.1.2 ile aynı kaynak hattından derlenir ama çalışan istemcide test edilmedi; küçük render/davranış farkları olabilir.
> - **26.2** - yeni render sistemini (`RenderType.prepare()`) hedefler; iki mixin kancası (`ModelFeatureRendererMixin.prepareModel`) bu sürümde henüz yok ve sessizce devre dışı kalır, bu yüzden model-feature görselleri eksik olabilir.
> - **1.21.5** - erken geliştirme portu ve **render'lar bozuk** (1.21.6 öncesi render sistemi: anlık GUI, `FogParameters`). Chams/Shader/Glint, sis tabanlı NoRender, Skybox gökyüzü rengi/karanlık disk geçersiz kılmaları, nametag eşya pipeline'ları ve yıldız bloom'u devre dışı veya kısıtlı; açılmayabilir de. Çalışan bir istemci için **26.1.2**, **1.21.11** veya **1.21.8** kullan.

## Özellikler

- **Özelleştirilebilir Click GUI** — stil, ölçek, animasyon hızı, renkler, sesler ve arayüz dili.
- **Oyun modülleri** — Combat, Movement, Player, Exploit, Render, Misc, Client ve HUD kategorileri.
- **HUD ve görsel özelleştirme** — yapılandırılabilir HUD öğeleri, render seçenekleri, fontlar, renkler ve efektler.
- **Presets ve yapılandırma** — preset kaydetme, yükleme, kopyalama, yeniden adlandırma ve geri yükleme; modül yapılandırmalarını içe/dışa aktarma.
- **Tuş atamaları ve komutlar** — modül tuşlarını yapılandırma ve ayarları oyun içi komut sistemiyle yönetme.
- **Protokol entegrasyonları** — ViaFabricPlus desteği ve Baritone API entegrasyonu.

Click GUI varsayılan olarak **Right Shift** tuşuna bağlıdır. İstemcinin tuş ayarlarından değiştirebilirsin.

## Gereksinimler

1. **Minecraft Java Edition** — 26.1.2, 1.21.11 veya 1.21.8 (kararlı); 26.1, 26.2 ve 1.21.5 deneysel.
2. **Java** — 26.x hedefleri için 25+, 1.21.x hedefleri için 21+.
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
| 26.1.2 | `cnclient-fabric-2.4.5.jar` | Kararlı |
| 1.21.11 | `cnclient-fabric-2.4.5-1.21.11.jar` | Kararlı |
| 1.21.8 | `cnclient-fabric-2.4.5-1.21.8.jar` | Kararlı |
| 26.1 | `cnclient-fabric-2.4.5-26.1.jar` | Deneysel |
| 26.2 | `cnclient-fabric-2.4.5-26.2.jar` | Deneysel |
| 1.21.5 | `cnclient-fabric-2.4.5-1.21.5.jar` | Erken geliştirme (render bozuk) |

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

Yukarıdaki normal `build` görevi Minecraft 26.1.2'yi hedefler. Aynı kaynak ağacından tüm release JAR'larını üretmek için multiversion script'ini kullanın. **Git**, Java 21 ve Java 25 gerekir:

```bash
./tools/multiversion/build.sh all
```

Windows'ta da çalıştırabilirsin - `.sh` dosyalarını Git Bash açar ve Git Bash, Git for Windows ile birlikte gelir; Linux, WSL veya ikinci bir makine gerekmez. Repo klasöründe Git Bash açıp (veya `bash` bulunan herhangi bir terminalde) şunu çalıştır:

```bash
bash tools/multiversion/build.sh all
```

Tüm JAR'lar `release/` dizinine yazılır.

### Geliştirme istemcisini çalıştırma

İsteğe bağlı `runClient` görevi yerel bir Prism Launcher örneğini destekler. `prismMinecraftDir` ve gerekiyorsa `prismAccountsPath` Gradle proje özelliklerini ayarlayın. Normal `build` için Prism Launcher gerekmez.

```powershell
.\gradlew.bat runClient -PprismMinecraftDir="D:/Path/To/Prism/instance/minecraft" -PprismAccountsPath="D:/Path/To/Prism/accounts.json"
```

## SSS

### Client güvenli mi?

İstemci tarafı bir mod için olabileceği kadar: cnclient açık kaynaktır, her satırını okuyabilir ve JAR'ı kendin bu repodan derleyebilirsin. Varsayılan olarak gizli servis çalıştırmaz ve verilerini bir yere yüklemez. Repo kökündeki `örnekler/` klasörü yalnızca geliştirme sırasında bakılan açık kaynak referans clientları barındırır - istemcinin parçası değildir ve çalışma anında hiç yüklenmez. Kod tarayıcıları ve antivirüs araçları bu klasörü bazen işaretler çünkü başka projelerin kaynak ve binary'leri orada durur; bu uyarılar referans koduyla ilgilidir, cnclient ile değil. Tek dışa giden özellik **Webhook** bildirim modülüdür ve **varsayılan olarak kapalıdır** - kendi hedefini ayarlamadıkça hiçbir şey göndermez. Oyun içinde `;webhook set <url>` (veya `;webhook telegram <bot-token> <chat-id>`) ile ya da Click GUI'de **Misc → WebhookNotifs** altından ayarlayabilirsin; ayarları Minecraft klasöründeki `cnclient-fabric/webhook.json` dosyasında tutulur. Birçok sunucunun utility client'ları yasakladığını unutma - kullanımın hesap riski sana aittir.

### Modüller nereden geliyor?

Bir modül eklenirken veya düzeltilirken uygulama, bu reponun kökündeki `örnekler/` klasöründe tutulan açık kaynak referans clientlarla karşılaştırılır. Her alt klasör bir upstream projedir; bunlar yalnızca referanstır ve derlenen JAR'ın içinde gelmez. Bir modül katkısı yapacaksan ya da bir özelliğin başka yerde nasıl yapıldığını göreceksen `örnekler/`'den başla.

### Hangi Minecraft sürümleri destekleniyor?

Kararlı hedefler 26.1.2 (birincil), 1.21.11 ve 1.21.8'dir. 26.1, 26.2 ve 1.21.5 deneysel/beta sürümlerdir - [Desteklenen sürümler](#desteklenen-sürümler) bölümündeki notlara bak.

### Ayarlarım nerede saklanıyor?

Her şey Minecraft klasöründeki `cnclient-fabric` dizinindedir: `modules.json`, `hud.json`, `colors.json`, `webhook.json`, `presets/` ve benzeri. Ayarlar oyun içinde `;` komut önekiyle veya Click GUI'den (varsayılan tuş: Right Shift) de değiştirilebilir.

### Nasıl derleyeceğim?

Yukarıdaki derleme bölümüne bak. Gereken sadece Git ve JDK - Windows'ta multiversion script'i Git Bash üzerinden çalışır.

### Hatayı nereye bildireceğim?

https://github.com/tealaxdevelopers/chinaclient/issues adresinde issue aç veya Discord'a katıl (https://discord.gg/rS8XsYKway).

## Lisans

Bu proje [MIT Lisansı](LICENSE) altında lisanslıdır. İçine paketlenen üçüncü taraf kütüphaneler kendi lisanslarını korur.

## Notlar

- `src/` tüm sürümler için de tek kaynaktır; ikinci bir kaynak ağacı tutulmaz.
- İsteğe bağlı entegrasyonlar istemcinin açılması için gerekli değildir.
- Depo aktif geliştirme altındadır; davranış ve uyumluluk commit'ler arasında değişebilir.
