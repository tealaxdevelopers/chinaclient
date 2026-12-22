# Changelog

## 2.4.5 — 2026-12-22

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
