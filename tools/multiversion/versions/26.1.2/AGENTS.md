projede araştirma ve ziyatet etme örnek kodlara bakma özelligin var örnekler dosyasında lokal dosyalar var onun dısında fetch webfect ve browser ve github mcp toolu gibi şeyler mevcut kullanabilirsin

ayrica ben izin verip demedigim sürece var olan modülün aynı işlevi ama baska kod baska isim modül olarak ekleme salaklık yapma var olanı güncelle geliştir 

hesaplama gibi şeyleri geliştirip düzenlerken sequentialthinking aracini kullan

ve şu zirvaligi yapma : /*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */
yani lisans bloğu

Konudan Sapma

## Çalışan Modüle Dokunma Kuralı (AutoEat dersi)

Çalışan bir modülü baştan yazma. AutoEat'te bunu yaptık: "hızlandıralım" derken item kullanımı, hotbar takası, tick sırası, Mainhand/Placement/AutoCrystal etkileşimlerini aynı anda değiştirdik. Sonraki her fix bir öncekini bozdu, en sonunda eski sürüme dönmek zorunda kaldık.

Bundan sonra:
- Önce `git log` ile modülün son çalışan halini bul; eski kod en iyi referanstır.
- Tek seferde tek davranış düzelt. Küçük diff, tek amaç. "Bir ara düzeltirim" dediğin şeyi aynı commit'e koyma.
- Her değişiklikten sonra `gradlew build` çalıştır ve asıl davranışı oyunda test et. Test geçmeden üstüne yeni değişiklik ekleme.
- Modül başka modüllerle iç içeyse (AutoEat, Placement, AutoCrystal, Mainhand gibi) "basit refactor" deme; yan etkilerini tek tek listeden geçir.
- Rewrite yerine eski kodu hedef alan minimal patch yap. Mecbur rewrite olacaksa önce eski dosyayı ayrı commit'te yedekle.
- Bir fix işe yaramadıysa üstüne fix yığma; bir adım geri dön, hangi değişikliğin bozduğunu bul.
- Ayarların anlamını sessizce değiştirme; mevcut config değerlerinin davranışı aynı kalsın.
- Büyük değişiklikten önce eski sürüme dönüş yolunu (commit hash) hazır tut.


