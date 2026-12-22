# chinaclient — full history report

Read-only analysis of `git log` from the first commit to `HEAD` (`main`, `5929e86`).
All facts below come from `git log`, `git show` and files read at `HEAD`.

## 1. Facts at a glance

| Item | Value |
| --- | --- |
| Branches | `main` (local and `origin/main`) |
| Total commits to HEAD | **41** |
| First commit | `7c01345` — 2026-12-18 22:34 +0300 — *fix(multiversion): resolve mixin module handles lazily instead of static capture* |
| Last commit | `5929e86` — 2026-12-22 17:50 +0100 — *Add greeting message in hi file* |
| Authors | tealaxbey (40 commits), piolunson (1 commit, `5929e86`) |
| Commits per day | 2026-12-18: 5, 2026-12-19: 14, 2026-12-20: 1, 2026-12-21: 8, 2026-12-22: 13 |
| Files in first commit | 12,522 files (+1,523,629 lines) |
| Java files: first commit → HEAD | 1,250 → 1,256 |
| Diff first commit → HEAD | 464 files changed, +8,469 / −38,731 |

## 2. What the first commit is

The first commit is **not** a scaffold. It is a **single large import of a complete client**:
12,522 files, including

- `src/` — the whole Fabric client (1,250 Java files),
- `mc-sources/` — 3,250 decompiled/plain Minecraft API text files for 1.21.11 (reference),
- `örnekler/` — 7,848 files of vendored open-source reference clients,
- `tools/multiversion/` — the guard preprocessor, `build.sh` and `config/` overrides for
  26.1, 26.2, 1.21.11, 1.21.8 and 1.21.5,
- `.github/workflows/` — `auto-merge.yml`, `keep-alive.yml`, `release.yml`, `social-notify.yml`,
- `libs/` — ViaFabricPlus 4.4.9 and 4.5.6, Baritone API, Baritone-Meteor.

So the earlier development history is **not in this repository**. The import commit already
contains: 8 module categories (client 14, combat 106, exploit 42, hud 29, misc 41, movement 45,
player 48, render 50 files), 212 files under `mixin/`, the Click GUI and its screens, the
Discord IPC library (`com.jagrosh.discordipc`), the PingBypass proxy (`china/pb`), presets,
commands and the six-version build.

README names the origin: a client "rebuilt from the Mio recreation lineage"; `LegacyBranding`
still migrates old `Mio`/`Zio` config names and watermark text.

## 3. Chronological phases

### Phase 1 — Multiversion and mixin hardening (2026-12-18, 5 commits)

Work starts immediately on the 26.2 / 1.21.x port and on the guard validator.

- `7c01345` import.
- `740b68c` — crystal attack veto shared with the 1.21.x placement path
  (`PlacementModule.findCrystalAtPosition`, replacing duplicated `//#if MC_1_21_11` blocks).
- `5bf2a82` "iq issue part 6" — `XCarryModule` change plus new `XCarryReturnKeeper`.
- `48e6aec` — unregister 26.2 mixins whose targets no longer exist.
- `a974c32` — `MultiversionTool validate` now fails when a registered mixin has no `@Mixin`.

### Phase 2 — 26.2 port (2026-12-19, 14 commits)

Most of the day is the 26.2 target. Round after round of shadow and injector repairs:

- `6c37d2e` — module enables queued during config load are applied on the first tick
  (`ModuleRegistry`, gate `Module.isClientReady()`).
- `8d1846d` — **the largest source addition of the history** (+1,290 lines, 12 files):
  `@Shadow`/accessor members that moved in 26.2 to `Gui`, `GameRenderer`, `Hud`; new
  `GuiAccessor`, `GameRendererAccessor` methods.
- `b3167e6` — `loom_jar` local in `build_version` in `build.sh`.
- `d8ea6f0` — `Gui.screen` shadowed instead of an unshadowed accessor.
- `9dcb8e3` "iq issue part 7" — render stack: new `GraphicsBackend`, changes to
  `BaseShaderPass`, `RenderUtils`, `ShaderPassRenderState`, `ShaderStageRenderState`,
  `VulkanShaderProgram`.
- `b9c54b7` — `MinecraftAccessor` kept a pure accessor interface; 26.2 teardown flag read
  through `GuiAccessor`.
- `c85fa37` — screenshot save lambda retargeted to `lambda$grab$3` on 26.2.
- `bb5b919`, `ac24ccf` — injector targets moved or retired for 26.2 (e.g. `SlimeBlock.bounceUp`
  folded into `Entity.restituteMovementAfterCollisions`; GUI extraction moved to
  `Gui.extractRenderState`).
- `99f8e27` "iq issue part 8" — HUD, AutoCrystal, Criticals, SpearAura, WebAura,
  ExtraScreenshot, Skybox plus all language files (20 files).
- `a728a87` — `ModelFeatureRendererRenderModelEvent` now posted from `prepareModel`.
- `32afe40` — first multi-agent audit (63 files, +700/−10,436): new `FollowerModule`,
  `WinRegistry`/`Pipe` fixes, and the **language files cut by ~2,500 lines each** (en_us,
  zh_cn, tr_tr, ru_ru), because unused keys were removed.
- `3fd247b` — `CallbackInfoReturnable` for `prepare()` injects in `RenderTypeMixin`.
- `19a3bfb` — Velocity/AntiClimb: Phase no longer re-applies the horizontal climb clamp.

### Phase 3 — Rendering fixes and the first deep audit (2026-12-20 → 2026-12-21)

- `08eb194` (12-20) — BlurModule: animation state self-heals, zero-radius GPU work skipped,
  empty mask guarded; dead `ScreenChangeEvent` use removed.
- `6c17821` (12-21) — **deep multi-agent audit, 241 files** (+3,087/−1,397), about 900 of the
  added lines are comments/Javadoc. Touches every area: commands, GUI components, modules,
  mixins, render, utils.
- `780cd06` — compile repair after that audit (slice placement, missing `Vec3` import, shape
  bounds, raw `Optional` cast).
- `9ec197f` — portable `ChunkPos` construction in `MapModule`, drop nonexistent `tickFov`
  on 1.21.11. This commit also **accidentally added** a temp `ENVERTempopencodejavac-out/`
  copy of two files.
- `5e5f8e4` — removes those accidental precheck sources.
- `8b744ff` — `GameProfile#getName` instead of nonexistent `name()`.
- `5185ac5` — cleanup pass, 135 files: dead code, duplicate guards, unused imports.

### Phase 4 — CI and artifacts (2026-12-21)

- `45a5025` — `release.yml` now builds a version matrix with layered Gradle cache and shorter
  retries.
- `c011ea6` — artifacts uploaded from one root (`gradlebot-output/`) so the release job finds
  the jars.

### Phase 5 — Audits, threads, commands, resources (2026-12-22, first half)

- `360516e` — second audit round, 59 files: SpearAura rework, PingBypass auth hardening,
  GUI screens (ClickGui, HudEditor, ShulkerPreview, ViewModelEditor), render pipelines.
- `81b5838` — command `shortId()` helper instead of `ResourceLocation#toShortString`
  (missing on 1.21.8).
- `9cb5eea` — thread-safety audit: bounded executor, cancellable AnchorAura scans,
  one-shot setting reads.
- `f939d7e` — AutoCrystal settings snapshot guarded for 1.21.11.
- `51d86c3` — removes stale per-version language overrides under
  `tools/multiversion/config/*` (−25,186 lines); only genuinely different resources remain.
- `74adaba` — 1.21.8: skip the ImmediatelyFast `BatchableBufferSource` cleanup mixin
  (field is not private).

### Phase 6 — PingBypass SSH tunnel and mod compatibility (2026-12-22, second half)

- `41c7665` — **feature**: new `pb/PbSshTunnel.java` (186 lines) and SSH options in the
  PingBypass module/config; `ConnectScreenMixin` updated.
- `11ffff4` — multiversion compatibility for ImmediatelyFast, Lithium, Baritone, Xaero
  (new `integrations/xaero/WaypointAdapter` + `XaeroWaypointAdapter`, compile-only with a
  disabled fallback) and ViaFabricPlus.
- `8ef2b9a` — the handshake keeps the real server host while the socket goes to the local
  proxy.
- `adcdcb0` — pending handshake host moved into `ServerAddressUtils` so mixins do not
  reference each other.
- `e8ecf7f` — the tunnel waits until the forwarded port accepts connections (5 s timeout)
  instead of a fixed sleep.
- `99e72a5` — third audit round, 39 files: AutoArmor elytra scoring, PingBypass teleport
  dedupe, thread-safety, mixins (`CameraMixin`, `PlayerMixin`, `AvatarRendererMixin`).
- `5929e86` — piolunson adds the `hi` file ("i wanted to say hi"). This is the only commit
  that is not a code change, and the only one by a second author.

## 4. Areas: what exists now and what the history did to them

| Area | State at HEAD | Change over the 41 commits |
| --- | --- | --- |
| `src/main/java/dev/tealaxdev/china/client/modules/` | 383 files in 8 categories (client, combat, exploit, hud, misc, movement, player, render) | Set essentially unchanged since import; only `FollowerModule`, `XCarryReturnKeeper` added. Most changes are fixes inside existing modules. |
| `mixin/` | 212 files | Largest churn. 26.2 shadow/injector retargets (`8d1846d`, `bb5b919`, `ac24ccf`, `c85fa37`), validator rules (`a974c32`), audit fixes (`6c17821`, `99e72a5`). |
| `client/gui/` (Click GUI, HUD editor, presets, trade, shulker, view-model screens) | 4 sub-packages + 18 screen files | Present at import; repaired by both audits and the cleanup pass. |
| `client/render/` (shaders, blur, chams, font atlas, post-processing) | 20+ classes, `render/text` | Import; then `9dcb8e3` (`GraphicsBackend`, Vulkan shader path), blur fix `08eb194`, many 1.21.5/26.2 guards. |
| `client/settings/`, `client/config/` | 75 setting classes, JSON config, presets, legacy migration | Import; cleanup and thread-safety (`9cb5eea`), resource/lang cleanup (`32afe40`, `51d86c3`). |
| `client/commands/` | 85 entries | Import; portability fixes (`81b5838`), audit rewrites across ~35 command files (`6c17821`). |
| `client/integrations/` (Baritone, Xaero, protocol) | bridge + disabled fallbacks | Xaero waypoint adapter became a real optional bridge in `11ffff4`. |
| `com.jagrosh.discordipc` (Discord rich presence) | full IPC client, pipe transports (Windows/Unix/Mac), `WinRegistry` | Import; audit fixes in `32afe40`. |
| `china/pb` (PingBypass Minecraft-in-Minecraft proxy) | 14 classes incl. `PbServer`, `PbSessionManager` | Import; hardened (`360516e`), gained SSH tunnel (`41c7665`, `8ef2b9a`, `adcdcb0`, `e8ecf7f`), teleport dedupe (`99e72a5`). |
| `client/media/`, `client/audio/` | Spotify/media sessions (Windows, MPRIS, Mac), offline sound | Import, untouched except audit touches. |
| Multiversion build (`tools/multiversion`) | 6 targets from one `src/`; 189 guarded files; `verify-mixins` | Validator grew stricter (`a974c32`, `48e6aec`); stale lang overrides removed (`51d86c3`); 26.2 guards added throughout. |
| CI (`.github/workflows`) | auto-merge, keep-alive, release, social-notify | Release reworked into a build matrix (`45a5025`) and fixed artifact paths (`c011ea6`). |
| Documentation | `README.md` + TR + RU, `AGENTS.md`, `tools/multiversion/README.md`, `VERSION-SPECIFIC.md` | README split into Stable / Experimental tables; FAQ crash section removed; audit rounds updated the docs. |

Overall direction of the whole history: **port and hardening, not feature growth.** The client
grew by only 6 Java files. Almost all commits are fixes: multiversion guards, mixin targets,
audits, thread-safety, CI and the single new PingBypass SSH feature.

## 5. Most recent commits (HEAD first)

1. `5929e86` 2026-12-22 — Add greeting message in hi file (piolunson)
2. `99e72a5` 2026-12-22 — third audit round: AutoArmor elytra scoring, pb teleport dedupe, thread-safety
3. `e8ecf7f` 2026-12-22 — fix(pb): wait until the SSH tunnel port listens before returning
4. `adcdcb0` 2026-12-22 — fix(pb): pending handshake host moved to `ServerAddressUtils`
5. `8ef2b9a` 2026-12-22 — fix(pb): real server host kept in the handshake
6. `11ffff4` 2026-12-22 — fix(mods): multiversion compatibility (ImmediatelyFast, Lithium, Baritone, Xaero, ViaFabricPlus)
7. `41c7665` 2026-12-22 — feat(pb): SSH tunnel support, hardened defaults
8. `74adaba` 2026-12-22 — fix(1.21.8): skip ImmediatelyFast buffer cleanup mixin
9. `51d86c3` 2026-12-22 — fix(multiversion): drop stale per-version lang overrides
10. `f939d7e` 2026-12-22 — fix(auto-crystal): settings snapshot guarded for 1.21.11

## 6. Full commit list (oldest first)

| # | Commit | Date | Author | Message |
|---:|---|---|---|---|
| 1 | `7c01345` | 2026-12-18 | tealaxbey | fix(multiversion): resolve mixin module handles lazily instead of static capture (full tree import) |
| 2 | `740b68c` | 2026-12-18 | tealaxbey | fix: share the crystal attack veto with the 1.21.x placement path |
| 3 | `5bf2a82` | 2026-12-18 | tealaxbey | iq issue part 6 (XCarry, XCarryReturnKeeper) |
| 4 | `48e6aec` | 2026-12-18 | tealaxbey | fix(26.2): unregister mixins whose targets no longer exist |
| 5 | `a974c32` | 2026-12-18 | tealaxbey | feat(multiversion): fail validate when a registered mixin lacks @Mixin |
| 6 | `6c37d2e` | 2026-12-19 | tealaxbey | fix: defer module enable side effects until the client is constructed |
| 7 | `8d1846d` | 2026-12-19 | tealaxbey | fix(26.2): resolve @Shadow members that moved to Gui/GameRenderer/Hud |
| 8 | `b3167e6` | 2026-12-19 | tealaxbey | fix(multiversion): declare loom_jar local in build_version |
| 9 | `d8ea6f0` | 2026-12-19 | tealaxbey | fix(26.2): shadow Gui.screen instead of calling the unshadowed accessor |
| 10 | `9dcb8e3` | 2026-12-19 | tealaxbey | iq issue part 7 (render stack, GraphicsBackend) |
| 11 | `b9c54b7` | 2026-12-19 | tealaxbey | fix(26.2): keep MinecraftAccessor a pure accessor interface |
| 12 | `c85fa37` | 2026-12-19 | tealaxbey | fix(26.2): retarget the screenshot save lambda to lambda$grab$3 |
| 13 | `bb5b919` | 2026-12-19 | tealaxbey | fix(26.2): move or retire injector targets that changed in 26.2 |
| 14 | `ac24ccf` | 2026-12-19 | tealaxbey | fix(26.2): retarget or explicitly guard the remaining 26.2 injector no-ops |
| 15 | `99f8e27` | 2026-12-19 | tealaxbey | iq issue part 8 (HUD, combat, lang files) |
| 16 | `a728a87` | 2026-12-19 | tealaxbey | fix(26.2): post ModelFeatureRendererRenderModelEvent from prepareModel |
| 17 | `32afe40` | 2026-12-19 | tealaxbey | fix: multi-agent audit across client, mixins and discordipc |
| 18 | `3fd247b` | 2026-12-19 | tealaxbey | fix(26.2): use CallbackInfoReturnable for prepare() injects in RenderTypeMixin |
| 19 | `19a3bfb` | 2026-12-19 | tealaxbey | fix(velocity): stop AntiClimb Phase from re-applying the horizontal climb clamp |
| 20 | `08eb194` | 2026-12-20 | tealaxbey | fix(blur): self-heal animation state, skip zero-radius GPU work, guard empty mask |
| 21 | `6c17821` | 2026-12-21 | tealaxbey | fix: multi-agent deep audit across all source areas |
| 22 | `780cd06` | 2026-12-21 | tealaxbey | fix: repair compile errors from the audit round |
| 23 | `9ec197f` | 2026-12-21 | tealaxbey | fix(multiversion): portable ChunkPos in MapModule, drop tickFov on 1.21.11 |
| 24 | `5e5f8e4` | 2026-12-21 | tealaxbey | chore: remove accidental temp precheck sources from the tree |
| 25 | `8b744ff` | 2026-12-21 | tealaxbey | fix(utils): use GameProfile#getName instead of nonexistent name() |
| 26 | `5185ac5` | 2026-12-21 | tealaxbey | refactor: cleanup pass - dead code, duplicate guards, unused imports |
| 27 | `45a5025` | 2026-12-21 | tealaxbey | ci: matrix builds with layered Gradle cache, shorter retries |
| 28 | `c011ea6` | 2026-12-21 | tealaxbey | ci: upload artifacts from a single root so the release job finds the jars |
| 29 | `360516e` | 2026-12-22 | tealaxbey | fix: second audit round, SpearAura rework, PingBypass auth hardening |
| 30 | `81b5838` | 2026-12-22 | tealaxbey | fix(commands): portable short id join (no ResourceLocation#toShortString) |
| 31 | `9cb5eea` | 2026-12-22 | tealaxbey | fix: thread-safety audit - bounded executor, cancellable AnchorAura scans |
| 32 | `f939d7e` | 2026-12-22 | tealaxbey | fix(auto-crystal): keep the settings snapshot guarded for 1.21.11 |
| 33 | `51d86c3` | 2026-12-22 | tealaxbey | fix(multiversion): drop stale per-version lang overrides |
| 34 | `74adaba` | 2026-12-22 | tealaxbey | fix(1.21.8): skip BatchableBufferSource cleanup mixin |
| 35 | `41c7665` | 2026-12-22 | tealaxbey | feat(pb): SSH tunnel support for the PingBypass proxy, hardened defaults |
| 36 | `11ffff4` | 2026-12-22 | tealaxbey | fix(mods): multiversion compatibility for ImmediatelyFast, Lithium, Baritone, Xaero, ViaFabricPlus |
| 37 | `8ef2b9a` | 2026-12-22 | tealaxbey | fix(pb): keep the real server host in the handshake |
| 38 | `adcdcb0` | 2026-12-22 | tealaxbey | fix(pb): move the pending handshake host into ServerAddressUtils |
| 39 | `e8ecf7f` | 2026-12-22 | tealaxbey | fix(pb): wait until the SSH tunnel port actually listens |
| 40 | `99e72a5` | 2026-12-22 | tealaxbey | fix: third audit round - AutoArmor elytra scoring, pb teleport dedupe, thread-safety |
| 41 | `5929e86` | 2026-12-22 | piolunson | Add greeting message in hi file |

## 7. Limits of this report

- The repository history starts at a **squashed import**. The "initial scaffold", client modules,
  GUI, rendering/blur, mixins and Discord IPC were all written before `7c01345`; the git history
  cannot show who added them or when. They are described here as they exist at HEAD.
- No builds were run (the task forbids it), so all statements about 26.2/1.21.x behavior come
  from commit messages and diffs, not from a test run.
- `mc-sources/` and `örnekler/` were read only by file count and name, not in detail.
