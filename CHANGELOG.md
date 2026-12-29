# Changelog

[Türkçe](CHANGELOG-tr.md) · [Русский](CHANGELOG-ru.md) · [Polish](CHANGELOG-pl.md)

## Unreleased

### Development note
- Management has been taken over.

### Fixed
- 1.21.8 and 1.21.5: the PlayerModel HUD draws the player again (it was an empty stub).
- 1.21.5: the armor HUD, inventory HUD, player model, chams and other off-screen effects are drawn (their blit pipelines were missing).
- 1.21.8: the armor HUD, inventory HUD, player model and other off-screen effects are visible again (their blit shaders did not compile).
- 26.2: Chams (and name tag items and shader outlines) no longer fail with `Cannot append draw after upload` and then spam `PreparedFrame already in use` every frame.
- 26.2: red and blue are no longer swapped in client GUI, HUD and world drawing.
- 26.2: opacity, fade and glint colour settings apply to vanilla model draws again.
- 26.2: skybox shader, sky fog and background colour, cloud colour and height, block outline replacement, freecam culling and the pre-entity world render event work again.
- 26.2: the game no longer crashes with a StackOverflowError when a rotation or position listener takes the centre of a box.
- 26.2: players and entities drawn by Chams through walls, logout spot models and name tag item icons are visible again (vanilla models were rejected by the reversed depth test).
- 26.2: the client HUD and HUD events run again.
- 26.2: the ClickGUI was black; client draws are deferred to the GUI pass again and its quads use a matching depth test.
- 26.2: ClickGUI panels that hang off the screen or are collapsed no longer drop their meshes and flood the log with scissor errors.
- 26.x: opening the ClickGUI no longer crashes 26.2 (the outline target became `final`), and item components bind at startup again (`Missing tag minecraft:is_fire`).
- 26.2: fixed a startup crash in the shader setup (`GameRenderer` was read before the game had assigned it).
- 26.x: Exclusive Fullscreen is turned off at startup, so going fullscreen no longer blanks the screen for several seconds.
- AntiElytraTarget, AutoAccept, ClickTP, FastProjectile, NoPush, SecretClose and UnfocusedFPS are registered again; `32afe403` had dropped them.
- 1.21.x: AutoEat GapOverride now eats the offhand gapple by itself at the Health/Hunger thresholds, as on 26.x.
- AutoEat GapOverride now moves a gapple from the inventory into the offhand itself and puts the previous item back afterwards.
- Minecraft 26.2 still crashed while initializing, on the chams vertex capture hook.
- Minecraft 26.2 crashed at startup; 14 mixin hooks were updated to the 26.2 code.
- 1.21.x: NoBob, the lightmap tint (1.21.8) and entity hiding (1.21.8) hooks did not match the game and now apply.
- Crash with VulkanMod when menu background blur was on.
- AutoArmor no longer swaps an equipped piece for an equally good spare.
- AutoCrystal no longer spams block break packets while putting out fire.
- Startup crash with VulkanMod on 1.21.11: the liquid glass shader failed to compile because its uniform arrays are not supported by VulkanMod's GLSL parser.

### PingBypass (client)
- Added an embedded SSH gate (`PbSshServer`): password or authorized-key login, forward-only to the local proxy listener, optional exec/shell.
- SSH settings are read from `pb.properties` as well as `config/pingbypass.properties`; camelCase aliases (`sshServer`, `sshPort`, `sshPassword`, ...) are accepted.
- The proxy listener now starts automatically when the SSH gate is enabled, and the tunnel hint prints the gate's own port.

### Added
- Full Liquid UI style, a Games module with its own screen, and a bind for AutoMace FakeFirework.
- PacketMonitor module (Misc): logs outgoing packet rates to help explain kicks.

### Build
- The build now fails when a mixin injector does not match the game version (`MixinInjectorCheck.java`).
- `build.sh all` builds several versions in parallel (`CN_JOBS` sets how many).
- Removed Gradle 10 deprecation warnings.
- Added CodeQL scanning; the generated `mc-sources/` dumps are no longer tracked.

## 2.4.5 - 2026-12-22

### Fixed
- Blur no longer turns the whole screen white.
  - Blur shader targets now clear to transparent instead of white (`dcf2f98`).
  - The blur mask sampler moved from texture unit 16 to texture unit 14, inside the GL 3.3 limit.
  - A leftover GUI scissor is now disabled during the fullscreen blur stage draw and restored after it.
  - The Vulkan blur target now clears to transparent black instead of white.
- OpenGL is now detected on 1.21.x in production. Before, the check looked for the dev class name only, so the client used the Vulkan shader path on OpenGL. The blur pipeline failed there and the screen turned white, then black.
- Default render color is now opaque on every render target (`dcf2f98`).
- The ImmediatelyFast mixin is now skipped when it cannot be aliased (`dcf2f98`).

### Versions
- Targets: 26.1.2, 26.1, 26.2, 1.21.11, 1.21.8, 1.21.5.
