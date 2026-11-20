# China Client (cnclient)

A client-side Fabric mod for **Minecraft 26.1.2**, focused on configurable gameplay modules, rendering, HUD customization, and a fully configurable Click GUI.

![China Client preview](<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3" />)

## Project information

| Item | Version / Details |
| --- | --- |
| Minecraft | **26.1.2** |
| Client version | **2.4.5** |
| Java | **25 or newer** |
| Fabric Loader | **0.20.1 or newer** |
| Fabric API | **0.155.3+26.1.2** |
| Environment | Client-side only |

## Highlights

- **Customizable Click GUI** — configurable style, scale, animation speed, colors, sounds, and interface language.
- **Gameplay modules** — organized into Combat, Movement, Player, Exploit, Render, Misc, Client, and HUD categories.
- **HUD and visual customization** — configurable HUD elements, rendering options, fonts, colors, and visual effects.
- **Presets and configuration** — save, load, copy, rename, and restore presets; import and export individual module configurations.
- **Keybinds and commands** — configure module keybinds and manage settings through the in-game command system.
- **Protocol integrations** — includes ViaFabricPlus integration support and a Baritone API integration.

The Click GUI is bound to **Right Shift** by default. You can change the keybind in the client.

## Requirements

To run cnclient, install:

1. Minecraft **Java Edition 26.1.2**.
2. **Java 25 or newer**.
3. **Fabric Loader 0.20.1 or newer**.
4. **Fabric API** built for Minecraft 26.1.2.

Optional integrations suggested by the mod include Baritone, Baritone-Meteor, ViaFabricPlus, Sodium, Lithium, ImmediatelyFast, EntityCulling, and Xaero's Minimap. Availability and compatibility depend on the version of each integration.

> cnclient is a client-side mod. It is not intended to be installed on a dedicated server.

## Installation

1. Set up Minecraft 26.1.2 with Fabric Loader.
2. Install the matching Fabric API version.
3. Download or build the cnclient JAR.
4. Put the JAR in your Minecraft `mods` directory.
5. Launch the Fabric profile.

Keep optional integration mods in the same `mods` directory when you use them. Libraries packaged inside cnclient's JAR are handled by Fabric Loader; do not extract them manually.

## Build from source

Make sure Git is installed. The Gradle wrapper downloads the required Gradle distribution and project dependencies.

### Windows

```powershell
git clone https://github.com/tealaxinprivetisleri/chinaclientontop.git
cd chinaclientontop
.\gradlew.bat build
```

### Linux / macOS

```bash
git clone https://github.com/tealaxinprivetisleri/chinaclientontop.git
cd chinaclientontop
./gradlew build
```

The built mod JAR is written to:

```
build/libs/
```

Use the Java 25 toolchain. Gradle may download it automatically if it is not already installed.

### Running the development client

The optional `runClient` task supports a local Prism Launcher instance. Set `prismMinecraftDir` and, when needed, `prismAccountsPath` as Gradle project properties to point it at your own instance and accounts file. A normal `build` does not require Prism Launcher.

```powershell
.\gradlew.bat runClient -PprismMinecraftDir="D:/Path/To/Prism/instance/minecraft" -PprismAccountsPath="D:/Path/To/Prism/accounts.json"
```

## Notes

- The project targets Minecraft **26.1.2**; do not assume builds for other Minecraft versions are compatible.
- Optional integrations are not all required to launch the client.
- This repository is under active development, so behavior and compatibility may change between commits.
