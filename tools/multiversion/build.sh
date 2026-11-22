#!/usr/bin/env bash
# Build both Minecraft versions from a single canonical src tree.
#
# The repository src/ is the 26.1.2 source. For the 1.21.11 build the
# version-specific files are read from git history (the verified 1.21.11
# file set recorded in the commit before the multiversion stores were
# removed) and materialized in a temporary git worktree. The working tree
# is never modified.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

# Gradle resolves a relative GRADLE_USER_HOME against the current directory.
# This script builds inside a temp worktree, so a relative value points at a
# nonexistent path there. Normalize it against the repository root.
if [ -n "${GRADLE_USER_HOME:-}" ]; then
  case "$GRADLE_USER_HOME" in
    /*) ;;
    *) GRADLE_USER_HOME="$(cd "$ROOT" && pwd -P)/$GRADLE_USER_HOME" ;;
  esac
  export GRADLE_USER_HOME
  mkdir -p "$GRADLE_USER_HOME"
fi

# Ref holding tools/multiversion/versions/1.21.11/ (the verified legacy set).
LEGACY_STORE="ceaa66d4d49d2ddd2f13124829aabb2c748a9308:tools/multiversion/versions/1.21.11"

JAR_LEGACY="cnclient-fabric-2.4.5-1.21.11.jar"
JAR_PORT="cnclient-fabric-2.4.5.jar"
WT=""
TMP=""

cleanup() {
  if [ -n "$WT" ]; then
    git -C "$ROOT" worktree remove --force "$WT" 2>/dev/null || true
  fi
  if [ -n "$TMP" ]; then
    rm -rf "$TMP" 2>/dev/null || true
  fi
}
trap cleanup EXIT

usage() {
  echo "Usage: ./tools/multiversion/build.sh [all|1.21.11|26.1.2]"
  exit 1
}

TARGET="${1:-all}"
case "$TARGET" in
  all|1.21.11|26.1.2) ;;
  *) usage ;;
esac

echo "=========================================="
echo "  CNClient single-source multi-version build"
echo "=========================================="

prepare_legacy() {
  local wt="$1" store="$2"

  # The legacy store is an overlay, not a full source tree: shared classes
  # (ClientAccess etc.) live only in HEAD. Drop 26.1.2-only files first, then
  # overlay the legacy files on top of the HEAD checkout.
  while IFS= read -r path; do
    rm -f "$wt/$path"
  done <<'PORT_ONLY'
.github/workflows/auto-merge.yml
.github/workflows/release.yml
README.md
src/main/java/dev/tealaxdev/china/client/bootstrap/ItemComponentsBootstrapper.java
src/main/java/dev/tealaxdev/china/client/commands/IgnoreCommand.java
src/main/java/dev/tealaxdev/china/client/commands/IgnoresCommand.java
src/main/java/dev/tealaxdev/china/client/modules/exploit/GhostBlockModule.java
src/main/java/dev/tealaxdev/china/client/modules/exploit/ItemFrameDupeModule.java
src/main/java/dev/tealaxdev/china/client/modules/misc/IgnoreModule.java
src/main/java/dev/tealaxdev/china/client/modules/movement/ElytraFollowerModule.java
src/main/java/dev/tealaxdev/china/client/parity/ParityDump.java
src/main/java/dev/tealaxdev/china/client/render/GuiDeferredDraws.java
src/main/java/dev/tealaxdev/china/client/render/GuiItemAtlasTexture.java
src/main/java/dev/tealaxdev/china/client/utils/movement/LandingPredictor.java
src/main/java/dev/tealaxdev/china/mixin/DynamicAtlasAllocatorAccessor.java
src/main/java/dev/tealaxdev/china/mixin/EntityFluidInteractionMixin.java
src/main/java/dev/tealaxdev/china/mixin/GuiItemAtlasAccessor.java
src/main/java/dev/tealaxdev/china/mixin/GuiRenderStateAccessor.java
src/main/java/dev/tealaxdev/china/mixin/GuiRendererAccessor.java
src/main/java/dev/tealaxdev/china/mixin/MaterialInfoMixin.java
src/main/java/dev/tealaxdev/china/mixin/MaterialInfoModuleBindings.java
src/main/java/dev/tealaxdev/china/mixin/RegistryDataCollectorMixin.java
src/main/resources/assets/cnclient/shaders/core/item_nolight.vsh
src/main/resources/assets/minecraft/shaders/core/zio_lightmap.fsh
src/main/resources/assets/minecraft/shaders/core/zio_lines_smooth.fsh
src/main/resources/assets/minecraft/shaders/core/zio_lines_smooth.vsh
src/main/resources/assets/minecraft/shaders/core/zio_occlusion.fsh
src/main/resources/assets/minecraft/shaders/core/zio_pos_tex_color.fsh
src/main/resources/assets/minecraft/shaders/core/zio_pos_tex_color.vsh
PORT_ONLY

  cp -a "$store/src/." "$wt/src/"

  # VulkanMod guards landed after the legacy store was recorded. Apply them
  # on top of the legacy files so 1.21.11 does not compile OpenGL shaders
  # while VulkanMod is active.
  local fixes="$ROOT/tools/multiversion/legacy-fixes"
  cp "$fixes/RenderUtils.java" "$wt/src/main/java/dev/tealaxdev/china/client/render/RenderUtils.java"
  cp "$fixes/ShaderRegistry.java" "$wt/src/main/java/dev/tealaxdev/china/client/managers/ShaderRegistry.java"
  cp "$fixes/RenderStateManager.java" "$wt/src/main/java/dev/tealaxdev/china/client/managers/RenderStateManager.java"
  cp "$fixes/MarkerTracerRenderer.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/render/MarkerTracerRenderer.java"
  cp "$fixes/LightTextureMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/LightTextureMixin.java"
  cp "$fixes/GameRendererMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/GameRendererMixin.java"
  cp "$fixes/AmbienceModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/render/AmbienceModule.java"
  cp "$fixes/ShaderPassRenderState.java" "$wt/src/main/java/dev/tealaxdev/china/client/render/ShaderPassRenderState.java"
  cp "$fixes/BlurModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/render/BlurModule.java"
  cp "$fixes/PostProcessShaderPass.java" "$wt/src/main/java/dev/tealaxdev/china/client/render/PostProcessShaderPass.java"
  cp "$fixes/LoadingOverlayMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/LoadingOverlayMixin.java"
  cp "$fixes/ServerStateManager.java" "$wt/src/main/java/dev/tealaxdev/china/client/managers/ServerStateManager.java"
  cp "$fixes/AntiVanishModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/exploit/AntiVanishModule.java"

  for f in build.gradle gradle.properties settings.gradle .gitignore; do
    if [ -f "$store/$f" ]; then
      cp "$store/$f" "$wt/$f"
    fi
  done

  # The wrapper properties select the Gradle version; the wrapper jar from
  # HEAD is reused.
  if [ -f "$store/gradle/wrapper/gradle-wrapper.properties" ]; then
    mkdir -p "$wt/gradle/wrapper"
    cp "$store/gradle/wrapper/gradle-wrapper.properties" "$wt/gradle/wrapper/"
  fi
}

build_version() {
  local version="$1" wt jar
  wt="$(mktemp -d)"
  WT="$wt"

  echo ""
  echo "--- Building Minecraft $version ---"
  git -C "$ROOT" worktree add --detach "$wt" HEAD >/dev/null

  if [ "$version" = "1.21.11" ]; then
    TMP="$(mktemp -d)"
    # git archive emits the tree root without the ref path prefix.
    git -C "$ROOT" archive "$LEGACY_STORE" | tar -x -C "$TMP"
    prepare_legacy "$wt" "$TMP"

    if [ -n "${JAVA_21_HOME:-}" ]; then
      export JAVA_HOME="$JAVA_21_HOME"
      export PATH="$JAVA_HOME/bin:$PATH"
    fi
    jar="$JAR_LEGACY"
  else
    if [ -n "${JAVA_25_HOME:-}" ]; then
      export JAVA_HOME="$JAVA_25_HOME"
      export PATH="$JAVA_HOME/bin:$PATH"
    fi
    jar="$JAR_PORT"
  fi

  (cd "$wt" && ./gradlew build -x test --no-daemon)

  mkdir -p "$ROOT/release"
  cp "$wt/build/libs/$jar" "$ROOT/release/$jar"
  echo "Built: release/$jar"

  git -C "$ROOT" worktree remove --force "$wt" 2>/dev/null || true
  WT=""
  if [ -n "$TMP" ]; then
    rm -rf "$TMP" 2>/dev/null || true
    TMP=""
  fi
}

case "$TARGET" in
  all)
    build_version "26.1.2"
    build_version "1.21.11"
    ;;
  *) build_version "$TARGET" ;;
esac

echo ""
echo "=========================================="
echo "  ALL BUILDS COMPLETED SUCCESSFULLY!"
echo "=========================================="
ls -lh "$ROOT/release/"*.jar
