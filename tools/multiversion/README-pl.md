# Budowanie wielu wersji z jednego źródła

[English](README.md) · [Türkçe](README-tr.md) · [Русский](README-ru.md)

Istnieje dokładnie jedno nadrzędne drzewo źródeł: `src/`. Kompiluje się z niego
zarówno Minecraft 26.1.2, jak i Minecraft 1.21.11. Historyczne drzewa źródeł
nie są przywracane i żaden moduł nie jest powielany dla wersji.

## Użycie

```bash
./tools/multiversion/build.sh all        # wszystkie sześć wersji
./tools/multiversion/build.sh 26.1.2
./tools/multiversion/build.sh 26.1
./tools/multiversion/build.sh 26.2
./tools/multiversion/build.sh 1.21.11
./tools/multiversion/build.sh 1.21.8
./tools/multiversion/build.sh 1.21.5   # wymaga bibliotek, zob. config/1.21.5/libs/README.txt
```

`all` buduje kilka wersji jednocześnie (mniej więcej jedna na 4 GB RAM).
`CN_JOBS=<n>` ustawia liczbę; `CN_JOBS=1` buduje po kolei z wyjściem na żywo.
Logi poszczególnych wersji trafiają do `work/logs/`.

W Windows użyj Git Bash (instalowany z Git for Windows): `bash tools/multiversion/build.sh all`. Linux, WSL ani drugi komputer nie są potrzebne.

Każde budowanie weryfikuje skompilowane mixiny względem prawdziwego jara
Minecrafta danej wersji (`MultiversionTool.java verify-mixins`): każdy element
`@Shadow`/`@Accessor`/`@Invoker` i każde odwołanie injectora `method = "..."`
musi istnieć w klasie, do której stosowany jest mixin, a mixin-interfejs
celujący w klasę może deklarować tylko metody `@Accessor`/`@Invoker` (inaczej
Mixin przerywa działanie klienta). Nic z tego nie widać przy kompilacji:
brakujący shadow lub mixin-interfejs bez accessora wysypuje klienta przy
ładowaniu mixinów, a brakujący cel injectora po prostu wyłącza hook
(`defaultRequire` wynosi 0). Dlatego są sprawdzane podczas budowania: brakujące
shadowy i błędne mixiny-interfejsy przerywają budowanie, a brakujące cele
injectorów są wypisywane jako ostrzeżenia.

Następnie `MixinInjectorCheck.java` sprawdza skompilowane injectory: metoda docelowa,
instrukcja `@At` i parametry handlera muszą zgadzać się z bytecode tej wersji,
w przeciwnym razie build się nie powiedzie (hooki z `require = 0` są pomijane).

Wymagany jest Git z obsługą worktree oraz zestaw narzędzi JDK 25 (działają na
nim Gradle 9 i Loom; samo narzędzie wielowersyjne to czysta Java, więc Node.js
nie jest potrzebny). Do sprawdzania wygenerowanych jarów służy `unzip`. JDK 21
służy do uruchomienia budowania 1.21.11; jego bytecode celuje w Javę 21. Gradle
wrapper pobiera Gradle i zależności, a resolver Foojay w `settings.gradle`
pobiera brakujące JDK. `JAVA_21_HOME` / `JAVA_25_HOME` nadpisują JDK dla
budowania; `GRADLE_USER_HOME` wybiera wspólną pamięć podręczną Gradle.

## Jak zapisane są różnice między wersjami

`src/` zawiera warunki na poziomie linii tam, gdzie API Minecrafta naprawdę się
różni:

```java
//#if MC_1_21_11          // 1.21.11 + 1.21.8 + 1.21.5 (starsza rodzina 1.21.x)
net.minecraft.client.GuiMessageTag tag = ...;
//#else
net.minecraft.client.multiplayer.chat.GuiMessageTag tag = ...;
//#endif
```

Różnica dotycząca 1.21.8 i 1.21.5 jest zagnieżdżona w starszej gałęzi
(`MC_1_21_8`); dotycząca tylko 1.21.5 używa `MC_1_21_5`:

```java
//#if MC_1_21_8
legacy1218OnlyCall();
//#else
legacy111Call();
//#endif
```

Rodzina 26.x działa tak samo. `MC_26_1_2` to warunek rodziny, którego wspólne
źródło już używa: obejmuje 26.1, 26.1.2 i 26.2 (26.1.2 to poprawka 26.1, a dla
26.2 nie ma jeszcze lokalnie zweryfikowanych różnic API). `MC_26_1` zawęża do
samego 26.1, a `MC_26_2` do samego 26.2:

```java
//#if MC_26_2
release262OnlyCall();
//#else
sharedBy261And262();
//#endif
```

`MultiversionTool.java` tworzy jeden wariant w tymczasowym worktree. Nigdy nie
zapisuje do źródeł w repozytorium. Niezmienione pliki są kompilowane z tych
samych bajtów dla obu celów.

W `config/1.21.11/`, `config/1.21.8/`, `config/1.21.5/`, `config/26.1/` i
`config/26.2/` znajdują się tylko pliki, których nie da się wyrazić warunkami w
źródle:

- `build.gradle`, `gradle.properties`, `settings.gradle`, ustawienia wrappera:
  inne wersje Minecraft/Fabric API, mapowania, wtyczka Loom i poziom wydania
  narzędzi.
- `libs/`: jary zależności dla danej wersji.
- `resources/`: `fabric.mod.json`, `cnclient.mixins.json`,
  `cnclient.accesswidener`, pliki językowe i jeden shader. JSON nie może
  zawierać warunków, więc to minimum metadanych i zasobów, które naprawdę się
  różnią.

`config/26.1.2/` nie jest potrzebny: pliki w katalogu głównym repozytorium to
już konfiguracja 26.1.2. `config/26.1/` i `config/26.2/` zawierają tylko pliki
faktycznie się od niej różniące (metadane gradle i `fabric.mod.json`); ich
źródło po preprocesingu jest identyczne z 26.1.2, więc zasoby nie są nakładane.

## Dodawanie zmiany

- **Kod wspólny:** edytuj `src/` raz.
- **Różnica API zależna od wersji:** dodaj warunek tylko wokół dotkniętych linii
  we wspólnym pliku. Obie gałęzie są w tym samym pliku, więc moduł, system lub
  narzędzie ma tylko jedną implementację.
- **Funkcja tylko dla jednej wersji:** obejmij warunkiem cały plik i zostaw go w
  tym samym drzewie źródeł.
- **Metadane budowania:** edytuj odpowiedni plik w `config/<version>/`.

Warunki można zagnieżdżać; zagnieżdżony blok jest emitowany tylko wtedy, gdy
aktywne są wszystkie gałęzie nadrzędne. Niesparowane lub zduplikowane znaczniki
warunków kończą się błędem plik:linia zamiast po cichu zepsutą kopią źródeł.

Wszystkie artefakty są zapisywane w `release/`:

- `cnclient-fabric-2.4.5.jar` (26.1.2)
- `cnclient-fabric-2.4.5-26.1.jar` (26.1)
- `cnclient-fabric-2.4.5-26.2.jar` (26.2)
- `cnclient-fabric-2.4.5-1.21.11.jar` (1.21.11)
- `cnclient-fabric-2.4.5-1.21.8.jar` (1.21.8)
- `cnclient-fabric-2.4.5-1.21.5.jar` (1.21.5)
