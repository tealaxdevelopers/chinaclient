# Multi-Version Build System for CNClient

This system allows building CNClient for both **Minecraft 26.1.2** and **Minecraft 1.21.11** directly from the single `main` branch.

## Quick Commands

### Build Everything (Both 26.1.2 and 1.21.11)
```cmd
.\build-all.cmd
```
or in PowerShell:
```powershell
powershell -ExecutionPolicy Bypass -File .\build-all.ps1
```
Built jars are placed in `release/`:
- `release/cnclient-fabric-2.4.5.jar` (Minecraft 26.1.2)
- `release/cnclient-fabric-2.4.5-1.21.11.jar` (Minecraft 1.21.11)

### Build a Single Version
```cmd
.\build-version.cmd 26.1.2
.\build-version.cmd 1.21.11
```

### Switch Active Workspace Version
To work in an IDE on a specific version:
```cmd
.\switch-version.cmd 26.1.2
.\switch-version.cmd 1.21.11
```

## Structure
- `tools/multiversion/versions/1.21.11/`: Version-specific files for 1.21.11
- `tools/multiversion/versions/26.1.2/`: Version-specific files for 26.1.2
- `tools/multiversion/manifest.json`: List of swapped, 26.1.2-only, and 1.21.11-only files
- `tools/multiversion/switch.py`: Python script orchestrating file switches
