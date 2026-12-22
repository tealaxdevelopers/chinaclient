# China Client (cnclient)

[Türkçe](README-tr.md) · [Русский](README-ru.md) · [Polish](README-pl.md)

Dolącz do naszej społeczności! https://discord.gg/rS8XsYKway

Client działający po stronie minecrafta ze wsparciem dla następujących wersjii **Minecraft 26.1.2**, **Minecraft 1.21.11** and **Minecraft 1.21.8** — konfigurowalne moduły, renderowanie, widżety HUD i w pełni konfigurowalne GUI.

![przykład China Client](https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3)

## Wspierane wersje

### Stable

| | Minecraft 26.1.2 | Minecraft 1.21.11 | Minecraft 1.21.8 |
| --- | --- | --- | --- |
| Wersja clienta | `2.4.5` | `2.4.5-1.21.11` | `2.4.5-1.21.8` |
| Java | 25 albo nowsza | 21 albo nowsza | 21 albo nowsza |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | `0.155.3+26.1.2` | `0.141.6+1.21.11` | `0.136.1+1.21.8` |
| Środowisko | Tylko client | Tylko client | Tylko client |

> **Notes:** **26.1.2** is the primary target and the recommended build. **1.21.11** and **1.21.8** share the legacy 1.21.x line; new features land on 26.x first, so a few render effects may behave differently there.

### Eksperymentalne werjse

| | Minecraft 26.1 | Minecraft 26.2 | Minecraft 1.21.5 |
| --- | --- | --- | --- |
| Wersja clienta | `2.4.5-26.1` | `2.4.5-26.2` | `2.4.5-1.21.5` |
| Java | 25 albo nowsza | 25 albo nowsz | 21 albo nowsz |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | matching 26.1 build | matching 26.2 build | matching 1.21.5 build |
| Środowisko | Tylko client | Tylko client | Tylko client |
| Status | Eksperymentalny | Eksperymentalny | Wczesny prototyp |

> **Możliwe problemy:**
> - **26.1** -zbudowane z danych z 26.1.2 ale nie testowane; spodziewaj się nieczęstych problemów z renderowaniem oraz małych róznic w zachowaniu.
> - **26.2** - targets the new render stack (`RenderType.prepare()`); two mixin hooks (`ModelFeatureRendererMixin.prepareModel`) do not exist there yet and silently no-op, so model-feature visuals may be missing.
> - **1.21.5** - early development port and **renders are broken** (pre-1.21.6 render stack: immediate-mode GUI, `FogParameters`). Chams/Shader/Glint, fog-based NoRender, Skybox sky color/dark-disc overrides, nametag item pipelines and the star bloom are disabled or reduced, and it may fail to launch. Use **26.1.2**, **1.21.11** or **1.21.8** for a working client.

All targets are compiled from **one shared `src/` tree**. Version-specific API differences are isolated as inline guards; nothing is restored from an old source tree. See [tools/multiversion/README.md](tools/multiversion/README.md) and the [version-specific file list](tools/multiversion/VERSION-SPECIFIC.md).

## Features

- **Customizable Click GUI** — style, scale, animation speed, colors, sounds and interface language.
- **Gameplay modules** — Combat, Movement, Player, Exploit, Render, Misc, Client and HUD categories.
- **HUD and visual customization** — configurable HUD elements, rendering options, fonts, colors and effects.
- **Presets and configuration** — save, load, copy, rename and restore presets; import and export individual module configurations.
- **Keybinds and commands** — configure module keybinds and manage settings through the in-game command system.
- **Protocol integrations** — ViaFabricPlus support and a Baritone API integration.

The Click GUI is bound to **Right Shift** by default. Change it in the client's keybind settings.

## Requirements

1. **Minecraft Java Edition** — 26.1.2, 1.21.11 or 1.21.8 (stable); 26.1, 26.2 and 1.21.5 are experimental.
2. **Java** — 25+ for 26.x targets, 21+ for 1.21.x targets.
3. **Fabric Loader 0.18.6 or newer** — all versions use the same 0.18.x line.
4. **Fabric API** — the matching version from the table above.

Optional integrations suggested by the mod: Baritone, Baritone-Meteor, ViaFabricPlus, Sodium, Lithium, ImmediatelyFast, EntityCulling and Xaero's Minimap. None are required to launch.

> cnclient is a client-side mod. Do not install it on a dedicated server.

## Installation

1. Create a Fabric profile for your Minecraft version using Fabric Loader **0.18.6**.
2. Install the matching Fabric API.
3. Download the matching JAR from the [latest release](../../releases/latest).
4. Put the JAR in your Minecraft `mods` directory.
5. Launch the Fabric profile.

| Minecraft | JAR | Status |
| --- | --- | --- |
| 26.1.2 | `cnclient-fabric-2.4.5.jar` | Stable |
| 1.21.11 | `cnclient-fabric-2.4.5-1.21.11.jar` | Stable |
| 1.21.8 | `cnclient-fabric-2.4.5-1.21.8.jar` | Stable |
| 26.1 | `cnclient-fabric-2.4.5-26.1.jar` | Experimental |
| 26.2 | `cnclient-fabric-2.4.5-26.2.jar` | Experimental |
| 1.21.5 | `cnclient-fabric-2.4.5-1.21.5.jar` | Early development (renders broken) |

Optional integration mods go in the same `mods` directory. Libraries bundled inside cnclient's JAR are handled by Fabric Loader — do not extract them manually.

## Build from source

Make sure Git is installed. The Gradle wrapper downloads the required Gradle distribution and project dependencies.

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

The built mod JAR is written to:

```
build/libs/
```

Use the **Java 25** toolchain. Gradle may download it automatically if it is not already installed.

### Building all Minecraft versions

The plain `build` task above targets Minecraft 26.1.2. To produce all release JARs from the same source tree, use the multiversion script. It requires **Git**, Java 21 and Java 25:

```bash
./tools/multiversion/build.sh all
```

On Windows you can still run the `.sh` script - Git Bash is installed together with Git for Windows, so no Linux, WSL or second machine is needed. Open Git Bash in the repository folder (or use any terminal where `bash` is available) and run:

```bash
bash tools/multiversion/build.sh all
```

All JARs are written to `release/`.

### Running the development client

The optional `runClient` task supports a local Prism Launcher instance. Set `prismMinecraftDir` and, when needed, `prismAccountsPath` as Gradle project properties. A normal `build` does not require Prism Launcher.

```powershell
.\gradlew.bat runClient -PprismMinecraftDir="D:/Path/To/Prism/instance/minecraft" -PprismAccountsPath="D:/Path/To/Prism/accounts.json"
```

## FAQ

### Is the client safe?

As safe as a client-side utility mod can be: cnclient is open source, so you can read every line and build the JAR yourself from this repository. It does not run hidden services or upload your data anywhere by default. The `örnekler/` folder at the repository root only holds open-source reference clients used during development - it is not part of the client and is never loaded at runtime. Code scanners and antivirus tools sometimes flag that folder because it vendors third-party sources and binaries from other projects; those warnings are about the reference code, not about cnclient. The only outbound feature is the **Webhook** notification module, and it is **disabled by default** - it sends nothing until you configure your own destination. Set it in-game with `;webhook set <url>` (or `;webhook telegram <bot-token> <chat-id>`), or from the Click GUI under **Misc → WebhookNotifs**; its settings live in `cnclient-fabric/webhook.json` inside your Minecraft folder. Keep in mind that many servers forbid utility clients - the account risk of using one is yours.

### Where do the modules come from?

When a module is added or fixed, the implementation is checked against open-source reference clients kept in the `örnekler/` folder at the root of this repository. Each subfolder is one upstream project; they are reference material only and are not shipped inside the built JAR. If you want to contribute a module or see how a feature is implemented elsewhere, start in `örnekler/`.

### Which Minecraft versions are supported?

The stable targets are 26.1.2 (primary), 1.21.11 and 1.21.8. 26.1, 26.2 and 1.21.5 are experimental/beta builds - see the notes in [Supported versions](#supported-versions).

### Where are my settings stored?

Everything lives in the `cnclient-fabric` folder inside your Minecraft directory: `modules.json`, `hud.json`, `colors.json`, `webhook.json`, `presets/`, and so on. Settings can also be changed in-game with the `;` command prefix or the Click GUI (default key: Right Shift).

### How do I build it?

See the build section above. All you need is Git and a JDK - on Windows the multiversion script runs through Git Bash.

### Where do I report bugs?

Open an issue at https://github.com/tealaxdevelopers/chinaclient/issues or join the Discord (https://discord.gg/rS8XsYKway).

## License

This project is licensed under the [MIT License](LICENSE). Bundled third-party libraries keep their own licenses.

## Notes

- `src/` is the single source of truth for all versions; no second source tree is maintained.
- Optional integrations are not required to launch the client.
- This repository is under active development, so behavior and compatibility may change between commits.
