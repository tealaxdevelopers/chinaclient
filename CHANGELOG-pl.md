# Lista zmian

[English](CHANGELOG.md) · [Türkçe](CHANGELOG-tr.md) · [Русский](CHANGELOG-ru.md)

## Niewydane

### Notka deweloperska
- Zarządzanie projektem zostało przejęte.

### Naprawiono
- 1.21.8 i 1.21.5: HUD PlayerModel znów rysuje gracza (była pusta zaślepka).
- 1.21.5: rysowane są HUD zbroi i ekwipunku, model gracza, chams i inne efekty poza ekranem (brakowało ich pipeline'ów blit).
- 1.21.8: HUD zbroi i ekwipunku, model gracza i inne efekty rysowane poza ekranem są znów widoczne (ich shadery blit nie kompilowały się).
- 26.2: Chams (oraz przedmioty przy nickach i kontury shaderów) nie zgłasza już `Cannot append draw after upload` i nie zasypuje logu `PreparedFrame already in use` w każdej klatce.
- 26.2: czerwony i niebieski nie są już zamienione w rysowaniu GUI, HUD i świata klienta.
- 26.2: ustawienia przezroczystości, zanikania i koloru połysku znów działają na modelach vanilla.
- 26.2: znów działają shader skyboxa, mgła i kolor tła nieba, kolor i wysokość chmur, zastępowanie obrysu bloku, culling we freecamie i zdarzenie renderowania świata przed bytami.
- 26.2: gra nie kończy się już błędem StackOverflowError, gdy nasłuch rotacji lub pozycji pobiera środek boksu.
- 26.2: znów widać graczy i byty rysowane przez Chams przez ściany, modele logout spot i ikony przedmiotów w nametagach (modele vanilla odpadały na odwróconym teście głębi).
- 26.2: HUD klienta i zdarzenia HUD znów działają.
- 26.2: ClickGUI był czarny; rysowanie klienta znów jest odkładane do przebiegu GUI, a quady używają zgodnego testu głębi.
- 26.2: panele ClickGUI wystające poza ekran lub zwinięte nie gubią już rysowania i nie zalewają logu błędami scissor.
- 26.x: otwarcie ClickGUI nie wywala już 26.2 (outline target stał się `final`), a komponenty przedmiotów znów wiążą się przy starcie (`Missing tag minecraft:is_fire`).
- 26.2: naprawiono błąd przy starcie podczas konfiguracji shaderów (`GameRenderer` był odczytywany, zanim gra go przypisała).
- 26.x: Exclusive Fullscreen jest wyłączany przy starcie, więc przejście na pełny ekran nie wygasza już ekranu na kilka sekund.
- AntiElytraTarget, AutoAccept, ClickTP, FastProjectile, NoPush, SecretClose i UnfocusedFPS są znów zarejestrowane; `32afe403` je usunął.
- 1.21.x: AutoEat GapOverride sam zjada jabłko z drugiej ręki przy progach Health/Hunger, tak jak na 26.x.
- AutoEat GapOverride sam przenosi jabłko z ekwipunku do drugiej ręki, a potem odkłada poprzedni przedmiot.
- Minecraft 26.2 nadal wyłączał się przy inicjalizacji przez hook przechwytujący wierzchołki chams.
- Minecraft 26.2 wyłączał się przy starcie; 14 hooków mixin dostosowano do kodu 26.2.
- 1.21.x: hooki NoBob, odcienia lightmapy (1.21.8) i ukrywania encji (1.21.8) nie pasowały do gry, teraz działają.
- Awaria z VulkanMod przy włączonym rozmyciu tła menu.
- AutoArmor nie zamienia już założonej części na równie dobrą zapasową.
- AutoCrystal nie zalewa już serwera pakietami niszczenia bloku podczas gaszenia ognia.
- Awaria przy starcie z VulkanMod na 1.21.11: shader liquid glass się nie kompilował, ponieważ parser GLSL w VulkanMod nie obsługuje tablic uniform.

### PingBypass (klient)
- Dodano wbudowaną bramkę SSH (`PbSshServer`): logowanie hasłem lub kluczem authorized-key, przekierowanie wyłącznie do lokalnego nasłuchu proxy, opcjonalnie exec/shell.
- Ustawienia SSH są czytane z `pb.properties` oraz z `config/pingbypass.properties`; akceptowane są aliasy camelCase (`sshServer`, `sshPort`, `sshPassword`, ...).
- Nasłuch proxy uruchamia się teraz automatycznie, gdy bramka SSH jest włączona, a podpowiedź o tunelu wypisuje port samej bramki.

### Dodano
- Styl interfejsu Full Liquid, moduł Games z własnym ekranem i klawisz dla AutoMace FakeFirework.
- Moduł PacketMonitor (Misc): zapisuje tempo wychodzących pakietów, aby wyjaśniać kicki.

### Budowanie
- Build kończy się błędem, gdy injector mixin nie pasuje do wersji gry (`MixinInjectorCheck.java`).
- `build.sh all` buduje kilka wersji równolegle (liczbę ustawia `CN_JOBS`).
- Usunięto ostrzeżenia Gradle 10 o przestarzałych wywołaniach.
- Dodano skanowanie CodeQL; wygenerowane zrzuty `mc-sources/` nie są już śledzone.

## 2.4.5 - 2026-12-22

### Naprawiono
- Rozmycie nie zamienia już całego ekranu w biały.
  - Cele shadera rozmycia są teraz czyszczone na przezroczysto zamiast na biało (`dcf2f98`).
  - Sampler maski rozmycia przeniesiono z texture unit 16 na 14, w granicach limitu GL 3.3.
  - Pozostały scissor GUI jest wyłączany na czas rysowania pełnoekranowego etapu rozmycia, a potem przywracany.
  - Cel rozmycia Vulkan jest teraz czyszczony na przezroczystą czerń zamiast na biało.
- OpenGL jest teraz wykrywany na 1.21.x w wersji produkcyjnej. Wcześniej sprawdzana była tylko nazwa klasy ze środowiska deweloperskiego, więc klient na OpenGL używał ścieżki shaderów Vulkan. Potok rozmycia tam zawodził, a ekran robił się biały, a potem czarny.
- Domyślny kolor renderowania jest teraz nieprzezroczysty na każdym celu renderowania (`dcf2f98`).
- Mixin ImmediatelyFast jest teraz pomijany, gdy nie można nadać mu aliasu (`dcf2f98`).

### Wersje
- Cele: 26.1.2, 26.1, 26.2, 1.21.11, 1.21.8, 1.21.5.
