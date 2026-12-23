\# AGENTS.md



Repo: \*\*China Client\*\* (`tealaxdevelopers`)



\## 1. Kapsam, Kod Hijyeni ve `.gitignore`

\- \*\*Tekrarlama yasağı:\*\* Benden açık onay almadan zaten mevcut olan bir fonksiyonu, sınıfı, mixin'i, packet'i veya yardımcıyı yeniden yazma/ekleme. Önce mevcut implementasyonu bul ve genişlet.

\- \*\*Ana yapıyı koru:\*\* İstenmeyen refaktör, dosya taşıma, alakasız format/import temizliği veya kapsam dışı değişiklik yapma.

\- \*\*`.gitignore` güvenliği:\*\* `.gitignore` kapsamında kalan dosyaları, build/cache kalıntılarını veya ignored artefaktları silme ya da üzerine yazma.



\## 2. Geçici Dosyalar ve CI-Only Derleme

\- \*\*Lokal derleme yerine `compileJava`:\*\* Lokal ortamda tam build/paketleme çalıştırma; derleme/doğrulama gerektiğinde `compileJava` odaklı ilerle veya pushladığında \*\*CI\*\* kendisi derlesin.

\- \*\*Temp izolasyonu:\*\* Geçici test scriptleri, deneme dosyaları, decompile/analiz çıktıları ve ara raporları ana repo dışında sistem `temp` dizininde oluştur ve işin bitince ana kod yapısını kirletmediğinden emin ol.



\## 3. OpenCode CLI Çalışma Kuralı

\- \*\*Ortam koşulu:\*\* Yalnızca \*\*OpenCode CLI\*\* üzerinde çalışırken aşağıdaki araç ve kurtarma kurallarını uygula:

&#x20; - \*\*Hesaplama ve mantık:\*\* Hasar, mesafe, timing, raycast, rotation, olasılık veya eşik gibi hesaplamaları tasarlarken/düzenlerken \*\*`@sequential-thinking`\*\* aracını kullan.

&#x20; - \*\*Edit / CRLF kurtarma:\*\* `edit` (`oldString`–`newString`) eşleşmesi başarısız olursa tahmin yürütme veya dosyayı sıfırdan yazma; dosyayı `read` ile baştan sona tam oku, satır sonlarının \*\*CRLF\*\* olduğunu hesaba katarak birebir bloğu al ve `edit` işlemini tekrar dene.

&#x20; - \*\*Araştırma ve dış araçlar:\*\* Önce lokal `examples/` (veya proje içi örnek) dosyalarını incele; gerektiğinde `fetch`, `webfetch`, `browser` ve \*\*GitHub MCP\*\* araçlarını kullan.



\## 4. Bytecode Analizi ve Reverse-Engineering

\- \*\*Bytecode doğrulama:\*\* Minecraft/Fabric/mapping/mixin davranışında veya imzada belirsizlik varsa varsayım yerine \*\*bytecode\*\* seviyesinde inceleme yap (ilgili sınıf/metodun bytecode'unu okuyup gerçek akışı doğrula).



\## 5. Çıktı Disiplini

\- Değişiklik özetinde dokunulan dosyaları, bytecode/kaynak dayanaklarını, varsayımları ve \*\*CI\*\*'da kontrol edilmesi gereken noktaları net yaz.

