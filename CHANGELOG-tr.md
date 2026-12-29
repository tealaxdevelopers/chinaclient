# Değişiklik Günlüğü

[English](CHANGELOG.md) · [Русский](CHANGELOG-ru.md) · [Polish](CHANGELOG-pl.md)

## Yayınlanmamış

### Geliştirme notu
- Yönetim devralındı.

### Düzeltildi
- 1.21.8 ve 1.21.5: PlayerModel HUD'u oyuncuyu yeniden çiziyor (boş bırakılmıştı).
- 1.21.5: zırh HUD'u, envanter HUD'u, oyuncu modeli, chams ve diğer ayrı hedefe çizilen efektler çiziliyor (blit pipeline'ları yoktu).
- 1.21.8: zırh HUD'u, envanter HUD'u, oyuncu modeli ve diğer ayrı hedefe çizilen efektler yeniden görünüyor (blit shader'ları derlenmiyordu).
- 26.2: Chams (ve isim etiketi eşyaları ile shader dış çizgileri) artık `Cannot append draw after upload` hatası verip ardından her karede `PreparedFrame already in use` yağdırmıyor.
- 26.2: client GUI, HUD ve dünya çizimlerinde kırmızı ile mavi artık yer değiştirmiyor.
- 26.2: opaklık, fade ve glint rengi ayarları vanilla model çizimlerinde yeniden uygulanıyor.
- 26.2: skybox shader'ı, gökyüzü sisi ve arka plan rengi, bulut rengi ve yüksekliği, blok çerçevesi değiştirme, freecam culling ve entity öncesi dünya çizim olayı yeniden çalışıyor.
- 26.2: bir rotation ya da konum dinleyicisi bir kutunun merkezini aldığında oyun artık StackOverflowError ile çökmüyor.
- 26.2: Chams'ın duvar arkasından çizdiği oyuncu ve entity'ler, logout spot modelleri ve nametag item ikonları yeniden görünüyor (vanilla modeller ters derinlik testinden geçemiyordu).
- 26.2: client HUD'u ve HUD olayları yeniden çalışıyor.
- 26.2: ClickGUI simsiyahtı; client çizimleri yeniden GUI geçişine erteleniyor ve dörtgenleri uyumlu derinlik testi kullanıyor.
- 26.2: ekrandan taşan veya kapalı ClickGUI panelleri artık çizimlerini kaybetmiyor ve logu scissor hatalarıyla doldurmuyor.
- 26.x: ClickGUI açmak artık 26.2'yi çökertmiyor (outline target `final` olmuştu); item component'ler açılışta yeniden bağlanıyor (`Missing tag minecraft:is_fire`).
- 26.2: shader kurulumundaki açılış çökmesi düzeltildi (`GameRenderer`, oyun atamadan önce okunuyordu).
- 26.x: Exclusive Fullscreen açılışta kapatılıyor; tam ekrana geçince ekran artık saniyelerce kararmıyor.
- AntiElytraTarget, AutoAccept, ClickTP, FastProjectile, NoPush, SecretClose ve UnfocusedFPS yeniden kayıtlı; `32afe403` bunları düşürmüştü.
- 1.21.x: AutoEat GapOverride artık Health/Hunger eşiğinde sol eldeki gapple'ı 26.x'teki gibi kendisi yiyor.
- AutoEat GapOverride artık envanterdeki gapple'ı sol ele kendisi alıyor, bitince eski eşyayı geri koyuyor.
- Minecraft 26.2 başlatılırken chams vertex yakalama kancası yüzünden hâlâ çöküyordu.
- Minecraft 26.2 açılışta çöküyordu; 14 mixin kancası 26.2 koduna göre güncellendi.
- 1.21.x: NoBob, lightmap tonu (1.21.8) ve entity gizleme (1.21.8) kancaları oyunla uyuşmuyordu, artık çalışıyor.
- Menü arka plan bulanıklığı açıkken VulkanMod ile çökme.
- AutoArmor artık giyili parçayı aynı değerdeki yedekle değiştirmiyor.
- AutoCrystal ateş söndürürken artık blok kırma paketi yağdırmıyor.
- 1.21.11'de VulkanMod ile açılışta çökme: VulkanMod'un GLSL ayrıştırıcısı uniform dizilerini desteklemediği için liquid glass shader'ı derlenemiyordu.

### PingBypass (istemci)
- Gömülü bir SSH kapısı eklendi (`PbSshServer`): parola veya authorized-key ile giriş, yalnızca yerel proxy dinleyicisine yönlendirme, isteğe bağlı exec/shell.
- SSH ayarları `config/pingbypass.properties` yanında `pb.properties` dosyasından da okunuyor; camelCase takma adlar (`sshServer`, `sshPort`, `sshPassword`, ...) kabul ediliyor.
- SSH kapısı açıkken proxy dinleyicisi artık otomatik başlıyor ve tünel ipucu kapının kendi portunu yazdırıyor.

### Eklendi
- Full Liquid arayüz stili, kendi ekranı olan Games modülü ve AutoMace FakeFirework için tuş ataması.
- PacketMonitor modülü (Misc): kick sebeplerini anlamak için giden paket hızını kaydeder.

### Derleme
- Bir mixin injector'ı oyun sürümüyle uyuşmazsa derleme artık başarısız oluyor (`MixinInjectorCheck.java`).
- `build.sh all` birden fazla sürümü paralel derliyor (sayıyı `CN_JOBS` belirler).
- Gradle 10 kullanımdan kaldırma uyarıları giderildi.
- CodeQL taraması eklendi; üretilen `mc-sources/` dökümleri artık depoda izlenmiyor.

## 2.4.5 - 2026-12-22

### Düzeltildi
- Blur artık tüm ekranı beyaza çevirmiyor.
  - Blur shader hedefleri artık beyaz yerine şeffaf temizleniyor (`dcf2f98`).
  - Blur maske sampler'ı texture unit 16'dan GL 3.3 sınırı içindeki 14'e taşındı.
  - Arta kalan GUI scissor, tam ekran blur aşaması çizilirken kapatılıyor ve sonrasında geri yükleniyor.
  - Vulkan blur hedefi artık beyaz yerine şeffaf siyaha temizleniyor.
- 1.21.x'te OpenGL artık production ortamında algılanıyor. Önceden kontrol yalnızca geliştirme ortamındaki sınıf adına bakıyordu, bu yüzden istemci OpenGL üzerinde Vulkan shader yolunu kullanıyordu. Blur pipeline'ı orada başarısız oluyor, ekran önce beyaz sonra siyah oluyordu.
- Varsayılan render rengi artık her render hedefinde opak (`dcf2f98`).
- ImmediatelyFast mixin'i takma adla bağlanamadığında artık atlanıyor (`dcf2f98`).

### Sürümler
- Hedefler: 26.1.2, 26.1, 26.2, 1.21.11, 1.21.8, 1.21.5.
