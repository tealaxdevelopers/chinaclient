# Per-module fidelity to the original source

This is an honest per-module view. **Surface fidelity** (class name, description, category, settings, lifecycle shape) is exact for every module. **Logic fidelity** is the tier shown below.

## Summary

| Tier | Modules | Meaning |
|---|---:|---|
| Exact | **12** | Body recovered from decompiled class; names/types cleaned only. |
| Close inferred | **38** | Zero-native body reconstructed from decompiled control flow; render/engine adapters simplified. |
| Inferred | **114** | Native module rewritten in clean Java; behavioral inference, never byte-exact. |
| Partial | **1** | Clean settings/lifecycle and inferred state, but original hook/body not fully recovered. |

Total: **165 modules**. Surface/settings: **exact** for all modules.

Native evidence support (not source similarity):

| Evidence support | Native modules |
|---|---:|
| Strong | **9** |
| Moderate | **69** |
| Sparse | **36** |

Strong/moderate/sparse describes **how much native evidence supports the rewrite**, not how close the Java body is to original source.

## Per-module table

| Category | Module | Clean code lines | Clean methods | Native methods | Fidelity | Evidence support | Note |
|---|---|---:|---:|---:|---|---|---|
| client | Anti Packet Kick | 74 | 7 | 13 | **Inferred** | Sparse | evidence sparse: LIFT 0.0%, full IR 53.8%, OK 92.3% |
| client | Cape | 89 | 4 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 18.5%, full IR 48.1%, OK 88.9%; API-limited approximation |
| client | Middle Click Friend | 121 | 11 | 21 | **Inferred** | Sparse | evidence sparse: LIFT 4.8%, full IR 52.4%, OK 85.7% |
| client | No Friend Damage | 117 | 11 | 15 | **Inferred** | Sparse | evidence sparse: LIFT 6.7%, full IR 53.3%, OK 53.3% |
| client | Protect | 46 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| client | Resource Pack Bypass | 111 | 9 | 36 | **Inferred** | Sparse | evidence sparse: LIFT 13.9%, full IR 58.3%, OK 75.0% |
| client | Spammer | 189 | 12 | 40 | **Inferred** | Moderate | evidence moderate: LIFT 2.5%, full IR 72.5%, OK 70.0%; API-limited approximation |
| client | Teams | 64 | 8 | 0 | **Exact** | n/a | zero-native recovered body |
| client | Transactions | 41 | 5 | 0 | **Close inferred** | n/a | zero-native recovered body |
| combat | Aim Assist | 338 | 20 | 49 | **Inferred** | Strong | evidence strong: LIFT 46.9%, full IR 32.7%, OK 95.9% |
| combat | Air Anchor | 137 | 9 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 22.2%, full IR 48.1%, OK 88.9% |
| combat | Anchor Macro | 442 | 22 | 74 | **Inferred** | Strong | evidence strong: LIFT 50.0%, full IR 33.8%, OK 86.5% |
| combat | Anti Bot | 171 | 10 | 40 | **Inferred** | Moderate | evidence moderate: LIFT 2.5%, full IR 75.0%, OK 65.0% |
| combat | Attribute Swap | 119 | 8 | 24 | **Inferred** | Moderate | evidence moderate: LIFT 4.2%, full IR 62.5%, OK 87.5%; API-limited approximation |
| combat | Auto Armor | 179 | 7 | 18 | **Inferred** | Moderate | evidence moderate: LIFT 5.6%, full IR 77.8%, OK 83.3%; API-limited approximation |
| combat | Auto Clicker | 162 | 10 | 36 | **Inferred** | Moderate | evidence moderate: LIFT 2.8%, full IR 75.0%, OK 55.6% |
| combat | Auto Crystal | 308 | 19 | 48 | **Inferred** | Moderate | evidence moderate: LIFT 27.1%, full IR 45.8%, OK 81.2% |
| combat | Auto Double Hand | 183 | 9 | 36 | **Inferred** | Moderate | evidence moderate: LIFT 2.8%, full IR 66.7%, OK 69.4% |
| combat | Auto Drain | 114 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| combat | Auto Dripstone | 159 | 10 | 30 | **Inferred** | Moderate | evidence moderate: LIFT 3.3%, full IR 70.0%, OK 70.0%; API-limited approximation |
| combat | Auto GApple | 150 | 7 | 35 | **Inferred** | Moderate | evidence moderate: LIFT 2.9%, full IR 68.6%, OK 57.1% |
| combat | Auto Hit Crystal | 211 | 14 | 28 | **Inferred** | Moderate | evidence moderate: LIFT 10.7%, full IR 60.7%, OK 96.4% |
| combat | Auto Jump Reset | 130 | 8 | 25 | **Inferred** | Moderate | evidence moderate: LIFT 4.0%, full IR 60.0%, OK 84.0% |
| combat | Auto Logout | 128 | 10 | 27 | **Inferred** | Sparse | evidence sparse: LIFT 3.7%, full IR 59.3%, OK 92.6%; API-limited approximation |
| combat | Auto Mace | 357 | 22 | 69 | **Inferred** | Strong | evidence strong: LIFT 36.2%, full IR 47.8%, OK 85.5% |
| combat | Auto MLG | 167 | 9 | 31 | **Inferred** | Moderate | evidence moderate: LIFT 3.2%, full IR 67.7%, OK 67.7% |
| combat | Auto Pearl Catch | 286 | 17 | 33 | **Inferred** | Moderate | evidence moderate: LIFT 3.0%, full IR 69.7%, OK 72.7% |
| combat | Auto Potion | 168 | 11 | 49 | **Inferred** | Moderate | evidence moderate: LIFT 4.1%, full IR 67.3%, OK 59.2%; API-limited approximation |
| combat | Auto Shield Break | 259 | 13 | 38 | **Inferred** | Moderate | evidence moderate: LIFT 5.3%, full IR 68.4%, OK 73.7%; API-limited approximation |
| combat | Auto Stun Slam | 284 | 16 | 64 | **Inferred** | Moderate | evidence moderate: LIFT 29.7%, full IR 51.6%, OK 70.3% |
| combat | Auto Tool | 195 | 11 | 24 | **Inferred** | Moderate | evidence moderate: LIFT 4.2%, full IR 62.5%, OK 79.2%; API-limited approximation |
| combat | Auto Totem | 228 | 13 | 30 | **Inferred** | Moderate | evidence moderate: LIFT 6.7%, full IR 70.0%, OK 66.7%; API-limited approximation |
| combat | Auto Trap | 377 | 20 | 55 | **Inferred** | Moderate | evidence moderate: LIFT 32.7%, full IR 47.3%, OK 83.6% |
| combat | Auto Web | 300 | 17 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 25.9%, full IR 40.7%, OK 92.6% |
| combat | Auto X-Bow | 278 | 13 | 26 | **Inferred** | Moderate | evidence moderate: LIFT 3.8%, full IR 61.5%, OK 96.2%; API-limited approximation |
| combat | Backtrack | 225 | 13 | 68 | **Inferred** | Strong | evidence strong: LIFT 36.8%, full IR 45.6%, OK 85.3%; API-limited approximation |
| combat | Cart Assist | 246 | 13 | 49 | **Inferred** | Moderate | evidence moderate: LIFT 2.0%, full IR 75.5%, OK 44.9% |
| combat | Cart Pearl Catch | 249 | 12 | 29 | **Inferred** | Moderate | evidence moderate: LIFT 3.4%, full IR 69.0%, OK 79.3%; API-limited approximation |
| combat | Cart Pop | 216 | 11 | 31 | **Inferred** | Moderate | evidence moderate: LIFT 3.2%, full IR 67.7%, OK 77.4% |
| combat | Criticals | 218 | 14 | 37 | **Inferred** | Moderate | evidence moderate: LIFT 2.7%, full IR 64.9%, OK 78.4% |
| combat | Crystal Optimizer | 99 | 6 | 19 | **Inferred** | Moderate | evidence moderate: LIFT 5.3%, full IR 63.2%, OK 47.4%; API-limited approximation |
| combat | Double Tap | 88 | 5 | 23 | **Inferred** | Moderate | evidence moderate: LIFT 4.3%, full IR 60.9%, OK 91.3% |
| combat | Elytra Swapper | 277 | 19 | 54 | **Inferred** | Moderate | evidence moderate: LIFT 3.7%, full IR 77.8%, OK 42.6%; API-limited approximation |
| combat | Fake Lag | 189 | 13 | 52 | **Inferred** | Moderate | evidence moderate: LIFT 32.7%, full IR 42.3%, OK 88.5%; API-limited approximation |
| combat | Hitbox | 184 | 11 | 55 | **Inferred** | Strong | evidence strong: LIFT 38.2%, full IR 38.2%, OK 83.6%; API-limited approximation |
| combat | Hotbar Restorer | 198 | 11 | 47 | **Inferred** | Moderate | evidence moderate: LIFT 2.1%, full IR 76.6%, OK 46.8%; API-limited approximation |
| combat | Kill Aura | 464 | 29 | 86 | **Inferred** | Strong | evidence strong: LIFT 47.7%, full IR 38.4%, OK 81.4% |
| combat | Knockback Displacement | 136 | 7 | 62 | **Inferred** | Strong | evidence strong: LIFT 38.7%, full IR 43.5%, OK 82.3% |
| combat | Mace Aura | 396 | 21 | 41 | **Inferred** | Moderate | evidence moderate: LIFT 12.2%, full IR 68.3%, OK 68.3% |
| combat | Mace Elytra Target | 337 | 19 | 49 | **Inferred** | Moderate | evidence moderate: LIFT 32.7%, full IR 44.9%, OK 89.8%; API-limited approximation |
| combat | Mace Swap | 194 | 11 | 26 | **Inferred** | Moderate | evidence moderate: LIFT 19.2%, full IR 53.8%, OK 96.2%; API-limited approximation |
| combat | No Miss | 139 | 5 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 52.6%, OK 94.7%; API-limited approximation |
| combat | Pearl Chaser | 276 | 13 | 30 | **Inferred** | Moderate | evidence moderate: LIFT 3.3%, full IR 66.7%, OK 66.7% |
| combat | Projectile Aim Bot | 320 | 18 | 23 | **Inferred** | Moderate | evidence moderate: LIFT 4.3%, full IR 65.2%, OK 78.3% |
| combat | Reach | 136 | 14 | 20 | **Inferred** | Moderate | evidence moderate: LIFT 0.0%, full IR 60.0%, OK 95.0% |
| combat | Refill | 284 | 16 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 7.4%, full IR 66.7%, OK 74.1% |
| combat | Shield Block | 191 | 10 | 29 | **Inferred** | Moderate | evidence moderate: LIFT 3.4%, full IR 69.0%, OK 72.4% |
| combat | Shield Drain | 150 | 10 | 25 | **Inferred** | Moderate | evidence moderate: LIFT 4.0%, full IR 64.0%, OK 84.0% |
| combat | Spear Dash | 312 | 14 | 42 | **Inferred** | Moderate | evidence moderate: LIFT 28.6%, full IR 52.4%, OK 83.3% |
| combat | Spear Double Tap | 382 | 23 | 36 | **Inferred** | Moderate | evidence moderate: LIFT 27.8%, full IR 47.2%, OK 83.3% |
| combat | Spear Lunge | 318 | 14 | 35 | **Inferred** | Moderate | evidence moderate: LIFT 22.9%, full IR 57.1%, OK 82.9% |
| combat | Spear Reach | 215 | 12 | 29 | **Inferred** | Sparse | evidence sparse: LIFT 13.8%, full IR 58.6%, OK 82.8% |
| combat | Stun Web | 359 | 21 | 42 | **Inferred** | Moderate | evidence moderate: LIFT 21.4%, full IR 59.5%, OK 78.6% |
| combat | Target Lock | 144 | 13 | 22 | **Inferred** | Sparse | evidence sparse: LIFT 9.1%, full IR 50.0%, OK 100.0%; API-limited approximation |
| combat | Target Margin | 147 | 13 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 52.6%, OK 94.7%; API-limited approximation |
| combat | Totem Hit | 112 | 10 | 22 | **Inferred** | Moderate | evidence moderate: LIFT 4.5%, full IR 63.6%, OK 90.9% |
| combat | Trigger Bot | 263 | 16 | 36 | **Inferred** | Moderate | evidence moderate: LIFT 8.3%, full IR 66.7%, OK 72.2% |
| combat | Uncharge Block | 97 | 8 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 57.9%, OK 94.7%; API-limited approximation |
| combat | Velocity | 151 | 10 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 3.7%, full IR 63.0%, OK 81.5%; API-limited approximation |
| combat | W-Tap | 159 | 11 | 28 | **Inferred** | Moderate | evidence moderate: LIFT 3.6%, full IR 64.3%, OK 78.6% |
| combat | Wind Charge Deflect | 176 | 14 | 26 | **Inferred** | Moderate | evidence moderate: LIFT 7.7%, full IR 61.5%, OK 76.9% |
| combat | Wind Hop | 223 | 16 | 31 | **Inferred** | Moderate | evidence moderate: LIFT 3.2%, full IR 74.2%, OK 83.9%; API-limited approximation |
| movement | Air Stuck | 69 | 8 | 17 | **Inferred** | Sparse | evidence sparse: LIFT 11.8%, full IR 52.9%, OK 88.2% |
| movement | Anti Web | 74 | 4 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 25.9%, full IR 44.4%, OK 88.9% |
| movement | Blink | 137 | 8 | 29 | **Inferred** | Moderate | evidence moderate: LIFT 3.4%, full IR 69.0%, OK 82.8% |
| movement | Bow Boost | 174 | 12 | 29 | **Inferred** | Moderate | evidence moderate: LIFT 10.3%, full IR 62.1%, OK 89.7% |
| movement | Bridge Assist | 175 | 9 | 35 | **Inferred** | Moderate | evidence moderate: LIFT 2.9%, full IR 65.7%, OK 80.0% |
| movement | Clutch | 123 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| movement | Fast Accel | 47 | 2 | 0 | **Close inferred** | n/a | zero-native recovered body |
| movement | Flight | 87 | 3 | 47 | **Inferred** | Strong | evidence strong: LIFT 38.3%, full IR 42.6%, OK 89.4% |
| movement | High Jump | 76 | 6 | 21 | **Inferred** | Sparse | evidence sparse: LIFT 4.8%, full IR 57.1%, OK 90.5% |
| movement | Instant Stop | 76 | 6 | 20 | **Inferred** | Moderate | evidence moderate: LIFT 5.0%, full IR 60.0%, OK 95.0% |
| movement | Inventory Move | 72 | 6 | 33 | **Inferred** | Moderate | evidence moderate: LIFT 3.0%, full IR 72.7%, OK 78.8% |
| movement | No Fall | 84 | 8 | 15 | **Inferred** | Sparse | evidence sparse: LIFT 6.7%, full IR 53.3%, OK 60.0% |
| movement | No Jump Delay | 87 | 7 | 15 | **Inferred** | Sparse | evidence sparse: LIFT 6.7%, full IR 53.3%, OK 93.3% |
| movement | No Push | 125 | 6 | 22 | **Inferred** | Sparse | evidence sparse: LIFT 4.5%, full IR 59.1%, OK 81.8% |
| movement | No Slow | 142 | 8 | 43 | **Inferred** | Strong | evidence strong: LIFT 51.2%, full IR 30.2%, OK 93.0% |
| movement | Null Movement | 81 | 7 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 52.6%, OK 63.2% |
| movement | Parkour | 86 | 5 | 20 | **Inferred** | Sparse | evidence sparse: LIFT 5.0%, full IR 55.0%, OK 85.0% |
| movement | Safe Walk | 80 | 4 | 20 | **Inferred** | Sparse | evidence sparse: LIFT 10.0%, full IR 55.0%, OK 90.0% |
| movement | Scaffold | 149 | 5 | 0 | **Close inferred** | n/a | zero-native recovered body |
| movement | Speed | 72 | 2 | 0 | **Close inferred** | n/a | zero-native recovered body |
| movement | Sprint | 62 | 1 | 0 | **Close inferred** | n/a | zero-native recovered body |
| movement | Strafe | 105 | 10 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 57.9%, OK 94.7% |
| movement | Super Firework | 101 | 7 | 18 | **Inferred** | Sparse | evidence sparse: LIFT 5.6%, full IR 55.6%, OK 94.4% |
| movement | Trident Boost | 95 | 6 | 26 | **Inferred** | Sparse | evidence sparse: LIFT 11.5%, full IR 50.0%, OK 96.2% |
| movement | Water Speed | 105 | 8 | 21 | **Inferred** | Sparse | evidence sparse: LIFT 4.8%, full IR 52.4%, OK 85.7% |
| player | Anti Invisible | 59 | 5 | 0 | **Exact** | n/a | zero-native recovered body |
| player | Anti Trap | 101 | 8 | 20 | **Inferred** | Moderate | evidence moderate: LIFT 5.0%, full IR 60.0%, OK 95.0% |
| player | Auto Exp | 94 | 7 | 20 | **Inferred** | Sparse | evidence sparse: LIFT 5.0%, full IR 55.0%, OK 95.0% |
| player | Auto Fish | 175 | 11 | 28 | **Inferred** | Sparse | evidence sparse: LIFT 3.6%, full IR 57.1%, OK 92.9% |
| player | Auto Lever Replace | 91 | 6 | 33 | **Inferred** | Moderate | evidence moderate: LIFT 21.2%, full IR 57.6%, OK 81.8% |
| player | Auto Market | 257 | 20 | 61 | **Inferred** | Moderate | evidence moderate: LIFT 29.5%, full IR 54.1%, OK 29.5%; API-limited approximation |
| player | Block Piercer | 163 | 9 | 23 | **Inferred** | Moderate | evidence moderate: LIFT 4.3%, full IR 60.9%, OK 91.3% |
| player | Chest Stealer | 267 | 19 | 46 | **Inferred** | Moderate | evidence moderate: LIFT 2.2%, full IR 73.9%, OK 54.3%; API-limited approximation |
| player | Click Actions | 178 | 11 | 21 | **Inferred** | Sparse | evidence sparse: LIFT 9.5%, full IR 57.1%, OK 95.2% |
| player | Custom Camera Distance | 19 | 2 | 0 | **Exact** | n/a | zero-native recovered body |
| player | Custom FOV | 51 | 7 | 23 | **Inferred** | Sparse | evidence sparse: LIFT 13.0%, full IR 52.2%, OK 91.3% |
| player | Elytra Target | 156 | 12 | 39 | **Inferred** | Moderate | evidence moderate: LIFT 33.3%, full IR 38.5%, OK 100.0% |
| player | Fake Player | 156 | 10 | 42 | **Inferred** | Moderate | evidence moderate: LIFT 9.5%, full IR 64.3%, OK 78.6% |
| player | Fast Place | 160 | 11 | 24 | **Inferred** | Sparse | evidence sparse: LIFT 4.2%, full IR 58.3%, OK 91.7% |
| player | Freecam | 178 | 16 | 46 | **Inferred** | Moderate | evidence moderate: LIFT 34.8%, full IR 45.7%, OK 89.1%; API-limited approximation |
| player | Full Bright | 54 | 5 | 0 | **Close inferred** | n/a | zero-native recovered body |
| player | Ghost Hand | 134 | 7 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 57.9%, OK 94.7% |
| player | Hit Sounds | 190 | 14 | 25 | **Inferred** | Sparse | evidence sparse: LIFT 4.0%, full IR 52.0%, OK 92.0% |
| player | Item Frame Blocker | 189 | 9 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 57.9%, OK 94.7% |
| player | Lever Replace | 167 | 10 | 28 | **Inferred** | Moderate | evidence moderate: LIFT 3.6%, full IR 71.4%, OK 75.0% |
| player | Mouse Tweaks | 243 | 15 | 44 | **Inferred** | Moderate | evidence moderate: LIFT 2.3%, full IR 70.5%, OK 40.9% |
| player | Multi Task | 94 | 9 | 15 | **Inferred** | Sparse | evidence sparse: LIFT 6.7%, full IR 46.7%, OK 93.3% |
| player | No Break Delay | 117 | 9 | 20 | **Inferred** | Sparse | evidence sparse: LIFT 5.0%, full IR 55.0%, OK 95.0% |
| player | No Clip | 203 | 12 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 5.3%, full IR 57.9%, OK 94.7% |
| player | No Miss Delay | 87 | 6 | 15 | **Inferred** | Sparse | evidence sparse: LIFT 6.7%, full IR 53.3%, OK 93.3% |
| player | No Sign Screen | 68 | 7 | 15 | **Inferred** | Sparse | evidence sparse: LIFT 6.7%, full IR 53.3%, OK 53.3% |
| player | No Swing | 53 | 7 | 19 | **Inferred** | Sparse | evidence sparse: LIFT 10.5%, full IR 52.6%, OK 94.7% |
| player | Nuker | 153 | 8 | 0 | **Close inferred** | n/a | zero-native recovered body |
| player | Slot Lock | 193 | 11 | 21 | **Inferred** | Moderate | evidence moderate: LIFT 4.8%, full IR 61.9%, OK 90.5% |
| visuals | 2D ESP | 51 | 1 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Activity Radar | 96 | 8 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Ambience | 123 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Anti Blind | 24 | 3 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Arrows | 79 | 1 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Aspect Ratio | 30 | 2 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Base Finder | 254 | 13 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Block ESP | 116 | 9 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Chams | 110 | 3 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | China Hat | 51 | 2 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Circle ESP | 54 | 1 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Entity ESP | 62 | 2 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Firework Spots | 68 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Friend Indicator | 33 | 1 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Glow | 33 | 3 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Hand Chams | 114 | 4 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Health Indicators | 62 | 2 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Hole ESP | 142 | 10 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Jump Circle | 100 | 5 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Leak ESP | 172 | 13 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Logout Spots | 78 | 7 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Nametags | 119 | 4 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Outlines | 65 | 2 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Particles | 90 | 5 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Pop Chams | 140 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Predictions | 86 | 4 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Shield Status | 59 | 4 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Skeleton ESP | 41 | 1 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Soul Effects | 98 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Sound ESP | 77 | 6 | 0 | **Exact** | n/a | zero-native recovered body |
| visuals | Swing Animations | 66 | 6 | 0 | **Partial** | n/a | zero-native recovered body |
| visuals | Target ESP | 86 | 2 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Tracers | 78 | 4 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Trails | 120 | 6 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Trajectories | 67 | 1 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Trap ESP | 111 | 7 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | Tunnel ESP | 135 | 9 | 0 | **Close inferred** | n/a | zero-native recovered body |
| visuals | View Model | 185 | 11 | 27 | **Inferred** | Moderate | evidence moderate: LIFT 3.7%, full IR 66.7%, OK 74.1% |
| visuals | XRay | 75 | 8 | 0 | **Close inferred** | n/a | zero-native recovered body |

## What "surface exact" means

- Class name, description, category: exact for all 165 modules.
- Settings: 1,817 declarations, 0 parity mismatches.
- Lifecycle methods: present for every module; 573 overrides across the tree.
- No `[TRACE]`, `[LIFT]`, `a/*` types, placeholders, or `UnsupportedOperationException` bodies in the clean tree.

## What "logic exact" does not mean

- 114 native modules are semantic rewrites, not original Java.
- Some low-level behavior is approximated where the clean API lacks packet fields, raw input, NBT/enchantment data, container screens, or camera entities.
- The original native evidence remains at `source/kuzi_logic/native_modules`: 562 LIFT / 2,952 TRACE / 104 UNRESOLVED across 3,618 methods.