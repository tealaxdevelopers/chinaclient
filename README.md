# China Client (cnclient)

A client-side Fabric mod for **Minecraft 26.1.2** and **Minecraft 1.21.11** — configurable gameplay modules, rendering, HUD widgets and a fully configurable Click GUI.

![China Client preview](https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3)

## Supported versions

| | Minecraft 26.1.2 | Minecraft 1.21.11 |
| --- | --- | --- |
| Client version | `2.4.5` | `2.4.5-1.21.11` |
| Java | 25 or newer | 21 or newer |
| Fabric Loader | **0.18.6** | **0.18.6** |
| Fabric API | `0.155.3+26.1.2` | `0.141.6+1.21.11` |
| Environment | Client only | Client only |

Both builds come from the same `main` branch. See [tools/multiversion/README.md](tools/multiversion/README.md) for how the version switch works.

## Highlights

- **Customizable Click GUI** — configurable style, scale, animation speed, colors, sounds and interface language.
- **Gameplay modules** — Combat, Movement, Player, Exploit, Render, Misc, Client and HUD categories.
- **HUD and visual customization** — configurable HUD elements, rendering options, fonts, colors and visual effects.
- **Presets and configuration** — save, load, copy, rename and restore presets; import and export individual module configurations.
- **Keybinds and commands** — configure module keybinds and manage settings through the in-game command system.
- **Protocol integrations** — ViaFabricPlus integration support and a Baritone API integration.

The Click GUI is bound to **Right Shift** by default. Change it in the client's keybind settings.

## Requirements

Install these for the Minecraft version you play:

1. **Minecraft Java Edition** — 26.1.2 or 1.21.11.
2. **Java** — 25+ for 26.1.2, 21+ for 1.21.11.
3. **Fabric Loader 0.18.6 or newer** — both versions use the same 0.18.x line; 0.19/0.20 are not required.
4. **Fabric API** — matching your Minecraft version (see the table above).

Optional integrations suggested by the mod: Baritone, Baritone-Meteor, ViaFabricPlus, Sodium, Lithium, ImmediatelyFast, EntityCulling and Xaero's Minimap. None are required to launch.

> cnclient is a client-side mod. Do not install it on a dedicated server.

## Installation

1. Create a Fabric profile for your Minecraft version using Fabric Loader **0.18.6**.
2. Install the matching Fabric API.
3. Get the matching JAR from `release/` or build it yourself.
4. Put the JAR in your Minecraft `mods` directory.
5. Launch the Fabric profile.

| Minecraft | JAR |
| --- | --- |
| 26.1.2 | `cnclient-fabric-2.4.5.jar` |
| 1.21.11 | `cnclient-fabric-2.4.5-1.21.11.jar` |

Optional integration mods go in the same `mods` directory. Libraries bundled inside cnclient's JAR are handled by Fabric Loader — do not extract them manually.

## Build from source

There is **one authoritative `src/` tree** used by both Minecraft versions. Minecraft-specific API differences are inline `//#if MC_1_21_11` guards; the build script materializes one variant into a temporary git worktree, so the repository source is never modified. Git (with worktree support), Node.js 12+, `unzip` and a JDK 25 toolchain must be installed; the Gradle wrapper downloads Gradle and the project dependencies, and Foojay resolves missing JDKs.

On Windows, run the script with Git Bash (`bash tools/multiversion/build.sh all`).

### Build both versions

```bash
./tools/multiversion/build.sh all
```

### Build one version

```bash
./tools/multiversion/build.sh 26.1.2
./tools/multiversion/build.sh 1.21.11
```

Both artifacts are written to `release/`. A plain `./gradlew build` in the repository root builds the 26.1.2 target only — it does not run the version preprocessor.

Building uses the **Java 25** toolchain and JDK 21 for the 1.21.11 build; Gradle/Foojay resolve missing ones automatically. `JAVA_21_HOME` / `JAVA_25_HOME` override the JDK per build.

### Running the development client

The optional `runClient` task supports a local Prism Launcher instance. Set `prismMinecraftDir` and, when needed, `prismAccountsPath` as Gradle project properties to point it at your own instance and accounts file. A normal `build` does not require Prism Launcher.

```powershell
.\gradlew.bat runClient -PprismMinecraftDir="D:/Path/To/Prism/instance/minecraft" -PprismAccountsPath="D:/Path/To/Prism/accounts.json"
```

## Notes

- `src/` is the single source of truth for both versions. Version-specific lines are guarded in place; only build configuration and resources that cannot contain comments are kept under `tools/multiversion/config/1.21.11/`. See [tools/multiversion/README.md](tools/multiversion/README.md) and the [version-specific file list](tools/multiversion/VERSION-SPECIFIC.md).
- Optional integrations are not all required to launch the client.
- This repository is under active development, so behavior and compatibility may change between commits.
