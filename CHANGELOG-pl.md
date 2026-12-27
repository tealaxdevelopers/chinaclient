# Lista zmian

[English](CHANGELOG.md) · [Türkçe](CHANGELOG-tr.md) · [Русский](CHANGELOG-ru.md)

## Niewydane

### Notka deweloperska
- Zarządzanie projektem zostało przejęte.

### Naprawiono
- Awaria przy starcie z VulkanMod na 1.21.11: shader liquid glass się nie kompilował, ponieważ parser GLSL w VulkanMod nie obsługuje tablic uniform.

### PingBypass (klient)
- Dodano wbudowaną bramkę SSH (`PbSshServer`): logowanie hasłem lub kluczem authorized-key, przekierowanie wyłącznie do lokalnego nasłuchu proxy, opcjonalnie exec/shell.
- Ustawienia SSH są czytane z `pb.properties` oraz z `config/pingbypass.properties`; akceptowane są aliasy camelCase (`sshServer`, `sshPort`, `sshPassword`, ...).
- Nasłuch proxy uruchamia się teraz automatycznie, gdy bramka SSH jest włączona, a podpowiedź o tunelu wypisuje port samej bramki.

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
