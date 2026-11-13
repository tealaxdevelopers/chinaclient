# Kuzi-style normalization audit

Kuzi's `StorageESP` is used as the **human-readability benchmark**: clean setting
types, a module base with `super(...)` + `registerSettings(...)`, lifecycle
methods (`onEnable`, `onDisable`, `onWorldLeave`, `onTick`), a render callback,
Yarn/Mojang names, and no native declarations in the readable class.

## Clean tree result

| Area | Count |
|---|---:|
| Modules | 165 |
| HUD widgets | 21 |
| GUI screens | 46 |
| Hook/Mixin shells | 97 |
| Settings fields normalized | 1817 |
| Settings mapped to clean types | 100% |
| Java classes generated | 350 |
| Compile validation | **PASS** (`javac`, 0 errors) |

## Kuzi reference vs Grim

| Property | Kuzi `StorageESP` | Grim clean tree |
|---|---|---|
| Setting types | `BoolSetting`, `SliderSetting`, `ColorSetting` | same clean names |
| Constructor | `super(...)` + `registerSettings(...)` | same |
| Lifecycle | `onEnable`, `onDisable`, `onWorldLeave`, `onTick` | same stubs |
| Render | `WorldRenderEvents.AfterEntities` | render stub + evidence link |
| Minecraft names | Yarn (`MinecraftClient`, `BlockPos`) | not fully mapped yet |
| Method bodies | real Java | reference stubs; native evidence sidecar |
| Native declarations | none | none in the clean class |

## Settings type normalization

| Runtime kind | Clean type | Count |
|---|---|---:|
| `slider_double` | SliderSetting | 509 |
| `boolean` | BoolSetting | 390 |
| `mode` | ModeSetting | 314 |
| `group` | GroupSetting | 157 |
| `range_double` | RangeSetting | 154 |
| `color` | ColorSetting | 113 |
| `multi_keybind` | MultiKeybindSetting | 107 |
| `multi_select` | MultiSelectSetting | 58 |
| `keybind` | KeybindSetting | 31 |
| `text` | TextSetting | 18 |
| `multi_select_int` | MultiSelectIntSetting | 12 |
| `action` | ActionSetting | 7 |
| `filter_group` | FilterGroupSetting | 4 |
| `label` | LabelSetting | 1 |
| `action_list` | ActionListSetting | 1 |

## Per-module scan

| Module | Class | Category | Settings | Native | Entered | OK | Clean class |
|---|---|---|---:|---:|---:|---:|---|
| Trigger Bot | `a.hX` | COMBAT | 21 | 36 | 36 | 26 | `TriggerBot` |
| Auto Logout | `a.xQ` | COMBAT | 8 | 27 | 27 | 25 | `AutoLogout` |
| Auto Shield Break | `a.hE` | COMBAT | 17 | 38 | 38 | 28 | `AutoShieldBreak` |
| Hitbox | `a.hP` | COMBAT | 11 | 55 | 55 | 46 | `Hitbox` |
| Kill Aura | `a.hu` | COMBAT | 38 | 86 | 86 | 70 | `KillAura` |
| Target Margin | `a.hq` | COMBAT | 6 | 19 | 19 | 18 | `TargetMargin` |
| Aim Assist | `a.x6` | COMBAT | 31 | 49 | 49 | 47 | `AimAssist` |
| Backtrack | `a.hJ` | COMBAT | 14 | 68 | 68 | 58 | `Backtrack` |
| Auto Web | `a.hx` | COMBAT | 31 | 27 | 27 | 25 | `AutoWeb` |
| Auto Trap | `a.hi` | COMBAT | 35 | 55 | 55 | 46 | `AutoTrap` |
| Anti Bot | `a.x_` | COMBAT | 6 | 40 | 40 | 26 | `AntiBot` |
| W-Tap | `a.hH` | COMBAT | 5 | 28 | 28 | 22 | `WTap` |
| Auto Drain | `a.xj` | COMBAT | 12 | 0 | 0 | 0 | `AutoDrain` |
| Auto Dripstone | `a.xp` | COMBAT | 1 | 30 | 30 | 21 | `AutoDripstone` |
| Auto Armor | `a.hn` | COMBAT | 22 | 18 | 18 | 15 | `AutoArmor` |
| No Miss | `a.hZ` | COMBAT | 5 | 19 | 19 | 18 | `NoMiss` |
| Fake Lag | `a.hF` | COMBAT | 10 | 52 | 52 | 46 | `FakeLag` |
| Uncharge Block | `a.hg` | COMBAT | 5 | 19 | 19 | 18 | `UnchargeBlock` |
| Reach | `a.hv` | COMBAT | 2 | 20 | 20 | 19 | `Reach` |
| Auto MLG | `a.xG` | COMBAT | 4 | 31 | 31 | 21 | `AutoMLG` |
| Auto Tool | `a.hN` | COMBAT | 6 | 24 | 24 | 19 | `AutoTool` |
| Auto Jump Reset | `a.xd` | COMBAT | 4 | 25 | 25 | 21 | `AutoJumpReset` |
| Velocity | `a.hc` | COMBAT | 18 | 27 | 27 | 22 | `Velocity` |
| Auto Exp | `a.uy` | PLAYER | 1 | 20 | 20 | 19 | `AutoExp` |
| Auto Market | `a.ur` | PLAYER | 3 | 61 | 18 | 18 | `AutoMarket` |
| Anchor Macro | `a.hk` | COMBAT | 30 | 74 | 74 | 64 | `AnchorMacro` |
| Auto Crystal | `a.ho` | COMBAT | 11 | 48 | 48 | 39 | `AutoCrystal` |
| Auto Hit Crystal | `a.hY` | COMBAT | 14 | 28 | 28 | 27 | `AutoHitCrystal` |
| Auto Double Hand | `a.hW` | COMBAT | 6 | 36 | 36 | 25 | `AutoDoubleHand` |
| Auto Totem | `a.he` | COMBAT | 23 | 30 | 30 | 20 | `AutoTotem` |
| Crystal Optimizer | `a.hI` | COMBAT | 0 | 19 | 19 | 9 | `CrystalOptimizer` |
| Sprint | `a.uD` | MOVEMENT | 7 | 0 | 0 | 0 | `Sprint` |
| Strafe | `a.uq` | MOVEMENT | 1 | 19 | 19 | 18 | `Strafe` |
| No Fall | `a.uF` | MOVEMENT | 0 | 15 | 15 | 9 | `NoFall` |
| No Push | `a.uu` | MOVEMENT | 2 | 22 | 22 | 18 | `NoPush` |
| Scaffold | `a.uv` | MOVEMENT | 52 | 0 | 0 | 0 | `Scaffold` |
| No Slow | `a.uM` | MOVEMENT | 5 | 43 | 43 | 40 | `NoSlow` |
| Trident Boost | `a.ug` | MOVEMENT | 2 | 26 | 26 | 25 | `TridentBoost` |
| Null Movement | `a.uZ` | MOVEMENT | 0 | 19 | 19 | 12 | `NullMovement` |
| Anti Web | `a.hp` | MOVEMENT | 3 | 27 | 27 | 24 | `AntiWeb` |
| Air Stuck | `a.hj` | MOVEMENT | 0 | 17 | 17 | 15 | `AirStuck` |
| Flight | `a.uE` | MOVEMENT | 7 | 47 | 47 | 42 | `Flight` |
| Blink | `a.h7` | MOVEMENT | 9 | 29 | 29 | 24 | `Blink` |
| Bow Boost | `a.hd` | MOVEMENT | 10 | 29 | 29 | 26 | `BowBoost` |
| Inventory Move | `a.u0` | MOVEMENT | 1 | 33 | 33 | 26 | `InventoryMove` |
| No Jump Delay | `a.uP` | MOVEMENT | 0 | 15 | 15 | 14 | `NoJumpDelay` |
| Bridge Assist | `a.hQ` | MOVEMENT | 12 | 35 | 35 | 28 | `BridgeAssist` |
| Safe Walk | `a.u2` | MOVEMENT | 1 | 20 | 20 | 18 | `SafeWalk` |
| Parkour | `a.ut` | MOVEMENT | 2 | 20 | 20 | 17 | `Parkour` |
| Custom FOV | `a.uU` | PLAYER | 1 | 23 | 23 | 21 | `CustomFOV` |
| Anti Invisible | `a.uH` | PLAYER | 11 | 0 | 0 | 0 | `AntiInvisible` |
| No Clip | `a.uL` | PLAYER | 6 | 19 | 19 | 18 | `NoClip` |
| No Break Delay | `a.un` | PLAYER | 1 | 20 | 20 | 19 | `NoBreakDelay` |
| Nuker | `a.u4` | PLAYER | 36 | 0 | 0 | 0 | `Nuker` |
| Elytra Target | `a.uw` | PLAYER | 7 | 39 | 39 | 39 | `ElytraTarget` |
| Click Actions | `a.uY` | PLAYER | 5 | 21 | 21 | 20 | `ClickActions` |
| Anti Trap | `a.u1` | PLAYER | 1 | 20 | 20 | 19 | `AntiTrap` |
| Fast Place | `a.ue` | PLAYER | 8 | 24 | 24 | 22 | `FastPlace` |
| Hit Sounds | `a.u3` | PLAYER | 5 | 25 | 25 | 23 | `HitSounds` |
| Slot Lock | `a.uB` | PLAYER | 1 | 21 | 21 | 19 | `SlotLock` |
| Multi Task | `a.ub` | PLAYER | 0 | 15 | 15 | 14 | `MultiTask` |
| Auto Fish | `a.u8` | PLAYER | 8 | 28 | 28 | 26 | `AutoFish` |
| Elytra Swapper | `a.hK` | COMBAT | 24 | 54 | 54 | 23 | `ElytraSwapper` |
| Chest Stealer | `a.uW` | PLAYER | 21 | 46 | 46 | 25 | `ChestStealer` |
| No Miss Delay | `a.uT` | PLAYER | 0 | 15 | 15 | 14 | `NoMissDelay` |
| Item Frame Blocker | `a.ua` | PLAYER | 2 | 19 | 19 | 18 | `ItemFrameBlocker` |
| Full Bright | `a.uK` | PLAYER | 4 | 0 | 0 | 0 | `FullBright` |
| Fake Player | `a.u5` | PLAYER | 2 | 42 | 42 | 33 | `FakePlayer` |
| Cape | `a.uo` | CLIENT | 4 | 27 | 27 | 24 | `Cape` |
| Custom Camera Distance | `a.uI` | PLAYER | 2 | 0 | 0 | 0 | `CustomCameraDistance` |
| Ghost Hand | `a.uR` | PLAYER | 0 | 19 | 19 | 18 | `GhostHand` |
| Freecam | `a.u9` | PLAYER | 7 | 46 | 46 | 41 | `Freecam` |
| No Swing | `a.uC` | PLAYER | 2 | 19 | 19 | 18 | `NoSwing` |
| Resource Pack Bypass | `a.xm` | CLIENT | 2 | 36 | 36 | 27 | `ResourcePackBypass` |
| Tracers | `a.Uu` | VISUALS | 14 | 0 | 0 | 0 | `Tracers` |
| Entity ESP | `a.UH` | VISUALS | 16 | 0 | 0 | 0 | `EntityESP` |
| Block ESP | `a.Ug` | VISUALS | 2 | 0 | 0 | 0 | `BlockESP` |
| Target ESP | `a.Uk` | VISUALS | 22 | 0 | 0 | 0 | `TargetESP` |
| Circle ESP | `a.Uc` | VISUALS | 17 | 0 | 0 | 0 | `CircleESP` |
| Sound ESP | `a.U8` | VISUALS | 3 | 0 | 0 | 0 | `SoundESP` |
| Glow | `a.ud` | VISUALS | 10 | 0 | 0 | 0 | `Glow` |
| Trajectories | `a.UM` | VISUALS | 4 | 0 | 0 | 0 | `Trajectories` |
| Arrows | `a.us` | VISUALS | 14 | 0 | 0 | 0 | `Arrows` |
| Jump Circle | `a.uG` | VISUALS | 31 | 0 | 0 | 0 | `JumpCircle` |
| Health Indicators | `a.uQ` | VISUALS | 12 | 0 | 0 | 0 | `HealthIndicators` |
| Aspect Ratio | `a.uf` | VISUALS | 2 | 0 | 0 | 0 | `AspectRatio` |
| Predictions | `a.Uo` | VISUALS | 15 | 0 | 0 | 0 | `Predictions` |
| Swing Animations | `a.UP` | VISUALS | 1 | 0 | 0 | 0 | `SwingAnimations` |
| View Model | `a.ui` | VISUALS | 30 | 27 | 27 | 20 | `ViewModel` |
| XRay | `a.UZ` | VISUALS | 4 | 0 | 0 | 0 | `XRay` |
| Nametags | `a.UE` | VISUALS | 23 | 0 | 0 | 0 | `Nametags` |
| Firework Spots | `a.up` | VISUALS | 2 | 0 | 0 | 0 | `FireworkSpots` |
| Logout Spots | `a.uO` | VISUALS | 7 | 0 | 0 | 0 | `LogoutSpots` |
| Anti Blind | `a.u_` | VISUALS | 2 | 0 | 0 | 0 | `AntiBlind` |
| Chams | `a.UD` | VISUALS | 64 | 0 | 0 | 0 | `Chams` |
| Protect | `a.xx` | CLIENT | 13 | 0 | 0 | 0 | `Protect` |
| Middle Click Friend | `a.x4` | CLIENT | 0 | 21 | 21 | 18 | `MiddleClickFriend` |
| Transactions | `a.xi` | CLIENT | 0 | 0 | 0 | 0 | `Transactions` |
| Projectile Aim Bot | `a.h2` | COMBAT | 13 | 23 | 23 | 18 | `ProjectileAimBot` |
| Lever Replace | `a.uz` | PLAYER | 3 | 28 | 28 | 21 | `LeverReplace` |
| Super Firework | `a.uX` | MOVEMENT | 1 | 18 | 18 | 17 | `SuperFirework` |
| Air Anchor | `a.hr` | COMBAT | 2 | 27 | 27 | 24 | `AirAnchor` |
| Mace Swap | `a.hL` | COMBAT | 11 | 26 | 26 | 25 | `MaceSwap` |
| Auto Stun Slam | `a.ha` | COMBAT | 10 | 64 | 64 | 45 | `AutoStunSlam` |
| Auto Pearl Catch | `a.h4` | COMBAT | 26 | 33 | 33 | 24 | `AutoPearlCatch` |
| Wind Hop | `a.hC` | COMBAT | 18 | 31 | 31 | 26 | `WindHop` |
| Mace Aura | `a.hh` | COMBAT | 26 | 41 | 41 | 28 | `MaceAura` |
| Double Tap | `a.hz` | COMBAT | 0 | 23 | 23 | 21 | `DoubleTap` |
| China Hat | `a.uj` | VISUALS | 10 | 0 | 0 | 0 | `ChinaHat` |
| Ambience | `a.u6` | VISUALS | 25 | 0 | 0 | 0 | `Ambience` |
| Trails | `a.UW` | VISUALS | 20 | 0 | 0 | 0 | `Trails` |
| Particles | `a.UJ` | VISUALS | 14 | 0 | 0 | 0 | `Particles` |
| Skeleton ESP | `a.Uy` | VISUALS | 12 | 0 | 0 | 0 | `SkeletonESP` |
| Auto Potion | `a.xO` | COMBAT | 12 | 49 | 49 | 29 | `AutoPotion` |
| Spear Reach | `a.hf` | COMBAT | 6 | 29 | 29 | 24 | `SpearReach` |
| Pop Chams | `a.UX` | VISUALS | 66 | 0 | 0 | 0 | `PopChams` |
| Auto Lever Replace | `a.ul` | PLAYER | 2 | 33 | 33 | 27 | `AutoLeverReplace` |
| Outlines | `a.UN` | VISUALS | 25 | 0 | 0 | 0 | `Outlines` |
| Hand Chams | `a.Uq` | VISUALS | 77 | 0 | 0 | 0 | `HandChams` |
| Speed | `a.uA` | MOVEMENT | 10 | 0 | 0 | 0 | `Speed` |
| Water Speed | `a.uc` | MOVEMENT | 0 | 21 | 21 | 18 | `WaterSpeed` |
| Criticals | `a.h0` | COMBAT | 27 | 37 | 37 | 29 | `Criticals` |
| Target Lock | `a.hD` | COMBAT | 3 | 22 | 22 | 22 | `TargetLock` |
| Friend Indicator | `a.u7` | VISUALS | 1 | 0 | 0 | 0 | `FriendIndicator` |
| No Sign Screen | `a.uV` | PLAYER | 0 | 15 | 15 | 8 | `NoSignScreen` |
| Attribute Swap | `a.xs` | COMBAT | 4 | 24 | 24 | 21 | `AttributeSwap` |
| Trap ESP | `a.Ul` | VISUALS | 4 | 0 | 0 | 0 | `TrapESP` |
| Hotbar Restorer | `a.hR` | COMBAT | 20 | 47 | 47 | 22 | `HotbarRestorer` |
| Block Piercer | `a.uk` | PLAYER | 2 | 23 | 23 | 21 | `BlockPiercer` |
| Auto GApple | `a.x7` | COMBAT | 6 | 35 | 35 | 20 | `AutoGApple` |
| Pearl Chaser | `a.ht` | COMBAT | 2 | 30 | 30 | 20 | `PearlChaser` |
| Spammer | `a.ux` | CLIENT | 16 | 40 | 40 | 28 | `Spammer` |
| Hole ESP | `a.U1` | VISUALS | 16 | 0 | 0 | 0 | `HoleESP` |
| Spear Lunge | `a.hs` | COMBAT | 11 | 35 | 35 | 29 | `SpearLunge` |
| Spear Dash | `a.h6` | COMBAT | 13 | 42 | 42 | 35 | `SpearDash` |
| Spear Double Tap | `a.h_` | COMBAT | 13 | 36 | 36 | 30 | `SpearDoubleTap` |
| Knockback Displacement | `a.hM` | COMBAT | 7 | 62 | 62 | 51 | `KnockbackDisplacement` |
| Mace Elytra Target | `a.hb` | COMBAT | 6 | 49 | 49 | 44 | `MaceElytraTarget` |
| Shield Block | `a.hA` | COMBAT | 1 | 29 | 29 | 21 | `ShieldBlock` |
| Shield Drain | `a.hT` | COMBAT | 3 | 25 | 25 | 21 | `ShieldDrain` |
| Mouse Tweaks | `a.uh` | PLAYER | 7 | 44 | 44 | 18 | `MouseTweaks` |
| 2D ESP | `a.Ur` | VISUALS | 12 | 0 | 0 | 0 | `TwoDESP` |
| Shield Status | `a.U0` | VISUALS | 5 | 0 | 0 | 0 | `ShieldStatus` |
| Anti Packet Kick | `a.xB` | CLIENT | 0 | 13 | 13 | 12 | `AntiPacketKick` |
| Auto Clicker | `a.xf` | COMBAT | 10 | 36 | 36 | 20 | `AutoClicker` |
| Soul Effects | `a.UF` | VISUALS | 24 | 0 | 0 | 0 | `SoulEffects` |
| Cart Assist | `a.hy` | COMBAT | 12 | 49 | 49 | 22 | `CartAssist` |
| Auto X-Bow | `a.h1` | COMBAT | 12 | 26 | 26 | 25 | `AutoXBow` |
| Teams | `a.um` | CLIENT | 0 | 0 | 0 | 0 | `Teams` |
| High Jump | `a.uN` | MOVEMENT | 3 | 21 | 21 | 19 | `HighJump` |
| Refill | `a.h9` | COMBAT | 27 | 27 | 27 | 20 | `Refill` |
| Clutch | `a.hG` | MOVEMENT | 22 | 0 | 0 | 0 | `Clutch` |
| No Friend Damage | `a.xS` | CLIENT | 0 | 15 | 15 | 8 | `NoFriendDamage` |
| Totem Hit | `a.hU` | COMBAT | 2 | 22 | 22 | 20 | `TotemHit` |
| Auto Mace | `a.h3` | COMBAT | 33 | 69 | 69 | 59 | `AutoMace` |
| Cart Pop | `a.hl` | COMBAT | 13 | 31 | 31 | 24 | `CartPop` |
| Cart Pearl Catch | `a.h8` | COMBAT | 13 | 29 | 29 | 23 | `CartPearlCatch` |
| Wind Charge Deflect | `a.hV` | COMBAT | 11 | 26 | 26 | 20 | `WindChargeDeflect` |
| Leak ESP | `a.Uv` | VISUALS | 21 | 0 | 0 | 0 | `LeakESP` |
| Base Finder | `a.U2` | VISUALS | 17 | 0 | 0 | 0 | `BaseFinder` |
| Activity Radar | `a.Ut` | VISUALS | 7 | 0 | 0 | 0 | `ActivityRadar` |
| Tunnel ESP | `a.UA` | VISUALS | 7 | 0 | 0 | 0 | `TunnelESP` |
| Fast Accel | `a.hO` | MOVEMENT | 3 | 0 | 0 | 0 | `FastAccel` |
| Instant Stop | `a.uJ` | MOVEMENT | 0 | 20 | 20 | 19 | `InstantStop` |
| Stun Web | `a.hm` | COMBAT | 30 | 42 | 42 | 33 | `StunWeb` |

## Closest Grim analogues to Kuzi `StorageESP`

| Module | Class | Shared setting labels |
|---|---|---|
| Base Finder | `a.U2` | outline, range, tracers |
| Leak ESP | `a.Uv` | fill, range, tracers |
| Hole ESP | `a.U1` | outline, range |
| Block ESP | `a.Ug` | range |
| Trap ESP | `a.Ul` | range |
| Tunnel ESP | `a.UA` | range |
| Glow | `a.ud` | range |
| Anti Invisible | `a.uH` | range |

`StorageESP` itself is not a Grim 5.0 module; these are the closest setting/behavior
analogues, not a 1:1 mapping.

## What the clean tree gives you

- Human-readable setting declarations with types, defaults, bounds, and options.
- `Module`/`HudWidget`/`GuiScreen` base classes and `grim.settings.*` API stubs.
- Lifecycle methods and a `registerSettings(...)` constructor for every module.
- HUD/GUI/hook shells with original class, role, evidence and notes.
- A project that actually compiles (`javac`), unlike the raw recovered tree.

## What is still not exact

- Method bodies are reference stubs. The recovered native bodies remain in
  `source/modules_semantic`, `source/native_map` and `source/runtime_trace`.
- Minecraft types are not yet fully mapped to Yarn/Mojang names in the clean tree.
- Hook/mixin shells describe targets and evidence; they are not executable mixins.
- Auto Market remains blocked by offline socket authentication.

## Compile

```powershell
cd source\kuzi_style
javac -d build/classes (Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object FullName)
```

The runnable client remains the recovered payload jar. This tree is the clean
human-facing reference surface.
