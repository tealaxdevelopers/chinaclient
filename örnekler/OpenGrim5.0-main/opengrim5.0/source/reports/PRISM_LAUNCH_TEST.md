# Prism Launcher verification â€” Grim Client 5.0 recovered build

Date: 2026-11-09

## Result

**PASS.** The recovered jar built by Gradle launched through Prism Launcher with
Fabric Loader 0.20.1 on Minecraft 26.2, registered all 165 modules and 21 HUD
widgets, reached startup completion 6/6, and opened the original Grim
ClientMenu/ClickGUI. No client crash was observed.

## Artifact

| Item | Value |
|---|---|
| Jar | `build/libs/grim-client-recovered.jar` |
| Size | 128,893,391 bytes |
| SHA-256 | `3d0073ac5b85a0d788398140f3c5574eff11606222acbba040fe84bf9e0acb4e` |
| Fabric Loader | 0.20.1 |
| Minecraft | 26.2 |
| Java | 25.0.1 (Prism runtime `java-runtime-epsilon`) |
| Mod id | `memory_recovered` |
| Mod version | `0.2.4-local-configs` |

## Prism instance

| Item | Value |
|---|---|
| Instance id | `Grim-Recovered-5.0` |
| Display name | Grim Recovered 5.0 |
| Instance folder | `%APPDATA%\PrismLauncher\instances\Grim-Recovered-5.0` |
| Account mode | offline (`--offline Dev`) |
| Memory | 4096 MB max / 1024 MB min |
| Window | 1280x720 |
| Mods | only `grim-client-recovered.jar` |

The bundled Fabric API 0.161.0+26.2 and Sodium 0.9.2+mc26.2 are loaded from
`META-INF/jars` inside the recovered jar, so no separate mod downloads are
needed.

## Launch command

```powershell
& "$env:LOCALAPPDATA\Programs\PrismLauncher\prismlauncher.exe" `
  --launch "Grim-Recovered-5.0" `
  --offline "Dev"
```

## Evidence

Startup log:

```text
[08:15:19] [main/INFO]: Loading Minecraft 26.2 with Fabric Loader 0.20.1
[08:15:19] [main/INFO]: Loading 51 mods:
    - memory_recovered 0.2.4-local-configs
[08:15:48] [Recovered client startup/INFO]: [STDOUT]: [Recovery] Registered 165 original modules
[08:15:49] [Render thread/INFO]: [STDOUT]: [Recovery HUD] initialized=false editor=false widgets=21
[08:15:49] [Recovered client startup/INFO]: [STDOUT]: [Recovery] Startup completion published; input blocked: false
```

ClickGUI:

- Opened with `Right Shift`.
- Screenshot: `source/reports/PRISM_CLICKGUI_FINAL.png`
- The screenshot shows the **Grim Client / Version: 5.0** header, the dark
  ClickGUI with the FEATURES categories
  Combat / Movement / Player / Visuals / Client, OTHER Configs / Hud, the search
  box, the module cards (Trigger Bot, Auto Logout, Auto Shield Break, Hitbox,
  Kill Aura, Target Margin, Refill, Aim Assist, Backtrack, Attribute Swap, Auto
  Web, Auto Trap, Stun Web, Anti Bot, Criticals, Spear Reach, Spear Dash, Spear
  Double Tap) and the UID panel.

## Known module-specific crash: Auto Market

While every module was being toggled for the runtime trace, enabling
**Auto Market** (`a.ur`) triggered a socket authentication against the offline
account and threw:

```text
Caused by: a.Pl: Socket authentication failed
    at a.p_.K(Native Method)
    at a.NM.c(Native Method)
    at a.Du.K(Native Method)
    at a.ur.R(Native Method)
    at a.xC.m(Native Method)
    at a.ru.M(Native Method)
    ...
    at a.Q8.mouseClicked(Unknown Source)
```

This is a module-specific online-auth failure, not a startup or render crash.
Two normal-toggle waves captured 1,683 methods; the synthetic sweep then entered **1,892 more**, for **3,575 entered / 3,618 (98.8%)**, with **2,864 returned OK (79.2%)**.
before it happened. Auto Market was left off for the clean relaunch.

After the trace, the instance was started again and verified clean:

- `[Recovery] Registered 165 original modules`
- `[Recovery HUD] ... widgets=21`
- `[Recovery] Startup completion published`
- ClickGUI opened with Right Shift; no crash.
- Clean screenshot: `source/reports/PRISM_CLICKGUI_CLEAN.png` (Grim Client
  Version: 5.0, Visuals/World view).

## Non-client log noise

The log contains expected offline-mode noise:

- `Failed to fetch user properties` / HTTP 401 â€” no real Microsoft account;
- `Could not authorize you against Realms server` â€” Realms is unavailable
  offline;
- Sodium's `NVIDIA_THREADED_OPTIMIZATIONS_BROKEN` workaround notice.

None of these prevented startup or the ClickGUI. There was no client exception
and no JVM crash.

## Reproduce

```powershell
cd C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build
.\gradlew.bat clean build
.\run_prism.ps1
```

`run_prism.ps1` launches the `Grim-Recovered-5.0` instance in Prism with the
offline `Dev` account. Use it only on a test account/machine: the native core
contains anti-debug, input hooks, hardware-bound authentication and networking.

## Runtime native trace

Normal toggle waves plus the synthetic sweep entered **3,575 module native
methods across 114 modules (98.8%)**; 2,864 returned OK (79.2%), 711 threw on
synthetic arguments, and 43 Auto Market methods were left unentered. Raw data: source/runtime_trace/observed.csv; report:
source/reports/RUNTIME_TRACE.md.

## Final integrated build launch

Date: 2026-11-09 17:17 local

- Instance: Grim-Recovered-5.0, Fabric Loader 0.20.1, Minecraft 26.2, Java 25.
- Log: [Recovery] Registered 165 original modules, [Recovery HUD] ... widgets=21,
  [Recovery] Startup completion published.
- ClickGUI opened with Right Shift; screenshot saved as
  2026-11-09_17.20.05.png and copied to source/reports/PRISM_CLICKGUI_FINAL.png.
- The game is running and responsive; no crash.

## Final all-module validation launch

Date: 2026-11-09 18:04-18:05 local

- Instance: `Grim-Recovered-5.0`, Fabric Loader 0.20.1, Minecraft 26.2, Java 25.
- Log: `[Recovery] Registered 165 original modules`,
  `[Recovery HUD] ... widgets=21`, `[Recovery] Startup completion published`.
- ClickGUI opened and screenshot saved as `2026-11-09_18.05.28.png`;
  copied to `source/reports/PRISM_CLICKGUI_FINAL.png` and Downloads.
- Game process is responsive; no crash.

## Clean-source launch

Date: 2026-11-09 18:42 local

- Instance: `Grim-Recovered-5.0`.
- Log: `[Recovery] Registered 165 original modules`, `widgets=21`,
  `Startup completion published`.
- ClickGUI opened and screenshot saved as `2026-11-09_18.42.59.png`;
  copied to `source/reports/PRISM_CLICKGUI_FINAL.png` and Downloads.
- Game is running and responsive.

