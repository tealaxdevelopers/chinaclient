# China Client (cnclient)

[Türkçe](README-tr.md) · [Русский](README-ru.md)

Join our community! https://discord.gg/rS8XsYKway

A client-side Fabric mod for **Minecraft 26.1.2**, **Minecraft 26.1**, **Minecraft 26.2**, **Minecraft 1.21.11** and **Minecraft 1.21.8** — configurable gameplay modules, rendering, HUD widgets and a fully configurable Click GUI.

![China Client preview](https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3)

## Supported versions

| | Minecraft 26.1.2 | Minecraft 26.1 | Minecraft 26.2 | Minecraft 1.21.11 | Minecraft 1.21.8 |
| --- | --- | --- | --- | --- | --- |
| Client version | `2.4.5` | `2.4.5-26.1` | `2.4.5-26.2` | `2.4.5-1.21.11` | `2.4.5-1.21.8` |
| Java | 25 or newer | 25 or newer | 25 or newer | 21 or newer | 21 or newer |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | `0.155.3+26.1.2` | `0.155.3+26.1.2` | `0.161.2+26.2` | `0.141.6+1.21.11` | `0.136.1+1.21.8` |
| Environment | Client only | Client only | Client only | Client only | Client only |

> **Note:** Minecraft 1.21.11 support is still under active development. For the best experience, we recommend using **Minecraft 26.1.2**.
>
> **Minecraft 1.21.5 (`cnclient-fabric-2.4.5-1.21.5.jar`) is an early development build.** It is an experimental port that has not been tested in a running client, so it may fail to launch and is **not guaranteed to open**. It targets the pre-1.21.6 render stack (immediate-mode GUI, `FogParameters`), so Chams/Shader/Glint, fog-based NoRender, Skybox sky color/dark-disc overrides, nametag item pipelines and the star bloom are disabled or reduced there. Use **Minecraft 26.1.2**, **1.21.11** or **1.21.8** for a working client.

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

1. **Minecraft Java Edition** — 26.1.2, 26.1, 26.2, 1.21.11 or 1.21.8.
2. **Java** — 25+ for 26.1.2, 26.1 and 26.2, 21+ for 1.21.11 and 1.21.8.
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

| Minecraft | JAR |
| --- | --- |
| 26.1.2 | `cnclient-fabric-2.4.5.jar` |
| 26.1 | `cnclient-fabric-2.4.5-26.1.jar` |
| 26.2 | `cnclient-fabric-2.4.5-26.2.jar` |
| 1.21.11 | `cnclient-fabric-2.4.5-1.21.11.jar` |
| 1.21.8 | `cnclient-fabric-2.4.5-1.21.8.jar` |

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

As safe as a client-side utility mod can be: cnclient is open source, so you can read every line and build the JAR yourself from this repository. It does not run hidden services. The one automatic outbound transfer is the crash report - sent by default when the client crashes, and fully disableable (see the crash report FAQ entry below). The `örnekler/` folder at the repository root only holds open-source reference clients used during development - it is not part of the client and is never loaded at runtime. Code scanners and antivirus tools sometimes flag that folder because it vendors third-party sources and binaries from other projects; those warnings are about the reference code, not about cnclient. Apart from crash reports, the only outbound feature is the **Webhook** notification module, and it is **disabled by default** - it sends nothing until you configure your own destination. Set it in-game with `;webhook set <url>` (or `;webhook telegram <bot-token> <chat-id>`), or from the Click GUI under **Misc → WebhookNotifs**; its settings live in `cnclient-fabric/webhook.json` inside your Minecraft folder. Keep in mind that many servers forbid utility clients - the account risk of using one is yours.

### Where do the modules come from?

When a module is added or fixed, the implementation is checked against open-source reference clients kept in the `örnekler/` folder at the root of this repository. Each subfolder is one upstream project; they are reference material only and are not shipped inside the built JAR. If you want to contribute a module or see how a feature is implemented elsewhere, start in `örnekler/`.

### Which Minecraft versions are supported?

26.1.2 (primary), 26.1, 26.2, 1.21.11, 1.21.8 and 1.21.5 (early development port - see the note above).

### Where are my settings stored?

Everything lives in the `cnclient-fabric` folder inside your Minecraft directory: `modules.json`, `hud.json`, `colors.json`, `webhook.json`, `presets/`, and so on. Settings can also be changed in-game with the `;` command prefix or the Click GUI (default key: Right Shift).

### How do I build it?

See the build section above. All you need is Git and a JDK - on Windows the multiversion script runs through Git Bash.

### Where do I report bugs?

Open an issue at https://github.com/tealaxdevelopers/chinaclient/issues or join the Discord (https://discord.gg/rS8XsYKway).

### What happens when the client crashes?

cnclient sends a crash report to the China Client collector automatically. It hooks Minecraft's crash report and the JVM's uncaught-exception handler, reduces the report to the lines needed for triage (exception headline, cause chain, stack frames, crashing thread) - chat, player list, world and session data are filtered out - and a short-lived child process posts it, so a crash during shutdown can still be delivered. The payload contains the timestamp, client and Minecraft versions, your username, OS, Java version, the filtered stack trace and, by default, the list of loaded mods.

Reporting is configured in `cnclient-fabric/crash-reporter.properties`:

```
server=https://your-collector.example/report   # empty disables reporting
token=shared-secret                           # optional, must match the collector
includeMods=true                              # attach the mod list
```

Without the file, reports go to the China Client collector. Set `server=` to an empty value to disable reporting entirely, or point it at your own collector. A normal exit or a forced kill sends nothing - only an actual crash is reported.

## License

This project is licensed under the [MIT License](LICENSE). Bundled third-party libraries keep their own licenses.

## Notes

- `src/` is the single source of truth for all versions; no second source tree is maintained.
- Optional integrations are not required to launch the client.
- This repository is under active development, so behavior and compatibility may change between commits.
