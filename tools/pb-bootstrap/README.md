# cnclient PingBypass Bootstrap

mcserverhost / Pterodactyl panelinde `server.jar` olarak calisan, arka planda
headless Minecraft client'i ayakta tutan bootstrap.

## Ne yapar

- Panelin `java -jar server.jar nogui` komutunu kabul eder.
- `SERVER_PORT` (veya `pb.properties` icindeki `port`) uzerinde minimal bir
  Minecraft status listener acar; panel sunucuyu online gorur.
- Vanilla sunucu gibi `Done (3.141s)!` loglarini basar.
- HeadlessMC'yi indirir, Fabric 1.21.11 + modlari kurar, Microsoft login
  gerekiyorsa device code'u konsola yazar.
- Headless client'i `-lwjgl -commands` ile baslatir ve hedef sunucuya
  `connect <host> <port>` gonderir.
- Client coker/exit ederse 5 saniye sonra yeniden baslatir.

## Dosyalar

Sunucu dizinine yukle:

- `server.jar` (bu projenin ciktisi)
- `pb.properties` (`pb.properties.example` dosyasini kopyala, target'i duzenle)
- `cnclient-fabric-2.4.5.jar` (client modu)

Bootstrap ilk acilista sunlari indirir:

- `headlessmc.jar` (HeadlessMC 2.10.0 wrapper)
- `~/.minecraft/mods/hmc-specifics-1.21.11-fabric-2.5.0.jar`
- `~/.minecraft/mods/hmc-optimizations-1.21.11-fabric-0.4.0.jar`
- `~/.minecraft/mods/fabric-api-0.141.6+1.21.11.jar`

## Ilk acilis

1. Panelde Java 21 sec.
2. Sunucuyu baslat.
3. Konsolda `Go to https://www.microsoft.com/link?otc=...` cikacak.
4. Telefon/bilgisayardan linke git, kodu gir, hesabi onayla.
5. Bootstrap `pb-auth.ok` dosyasini olusturur; sonraki acilislarda login sormaz.
6. Fabric kurulumu ve client acilisi 2-4 dakika surer.
7. `Headless client is connected to ...` satirini gorunce hedef sunucuda online.

## Ayarlar

`pb.properties`:

```properties
target=play.example.com:25565
port=25565
status=true
motd=PingBypass backend
memory=2G
minecraft=1.21.11
fabricLoader=0.18.6
hmcJar=headlessmc.jar
cnclientJar=cnclient-fabric-2.4.5.jar
```

`SERVER_PORT` environment degiskeni `port` degerini ezer.

## Derleme

```powershell
.\build.ps1
```

Cikti: `server.jar`. Java 17+ ile calisir; client 1.21.11 oldugu icin panelde
Java 21 secilmelidir.

## Sikinti giderme

- **Login tekrar soruyor**: `pb-auth.ok` silinmis olabilir; tekrar login et.
- **Mod indirilemedi**: panel outbound HTTPS'i kapatiyorsa jar'lari manuel
  `~/.minecraft/mods` icine yukle; bootstrap var olan dosyayi atlar.
- **Fabric kurulmuyor**: konsolda `Installed Fabric` satirini ara; HMC 2.10
  `fabric 1.21.11` komutunu kullanir.
- **Client aciliyor ama baglanmiyor**: `pb.properties` target'ini
  `host:port` formatinda ver; SRV gerekiyorsa gercek host:port yaz.
- **RAM yetmiyor**: `memory=2G` dene; 4 GB container icin 3G onerilir.
- **Panel `server.jar` disinda dosya kabul etmiyor**: `pb.properties` ve
  cnclient jar'ini FTP/file manager ile ayni dizine koy.
