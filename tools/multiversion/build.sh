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

  # Single-source build: the working tree is HEAD (the canonical 26.1.2 src)
  # and every shared class is used as-is. Only files that cannot compile
  # against 1.21.11 are touched: 26.1.2-only files are dropped, and the files
  # listed in overrides-1.21.11.txt are replaced by their 1.21.11 variants
  # from the legacy store. No full-tree copy: that would fork the source.
  # 26.1.2-only files with NO 1.21.11 counterpart. The render/mixin entries
  # below are not missing features: 1.21.11 has no GuiDeferredDraws /
  # GuiItemAtlasTexture / MaterialInfo / RegistryDataCollector API. Their
  # functionality is provided on 1.21.11 by MaterialMixin,
  # ItemBlockRenderTypesMixin and MeshDrawContext (all in the legacy store).
  # The zio_* / item_nolight shaders are superseded by the cnclient_* twins.
  # Everything else shared between the two versions is compiled from HEAD.
  while IFS= read -r path; do
    rm -f "$wt/$path"
  done <<'PORT_ONLY'
.github/workflows/auto-merge.yml
.github/workflows/release.yml
README.md
src/main/java/dev/tealaxdev/china/client/render/GuiDeferredDraws.java
src/main/java/dev/tealaxdev/china/client/render/GuiItemAtlasTexture.java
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

  # Minimal version-specific overlay. The 166 listed files use 26.1.2-only APIs;
  # their 1.21.11 variants already exist in the legacy store. Everything else
  # is compiled from the single canonical HEAD src.
  while IFS= read -r path; do
    if [ ! -f "$store/$path" ]; then
      echo "MISSING LEGACY OVERRIDE: $path" >&2
      exit 1
    fi
    mkdir -p "$wt/$(dirname "$path")"
    cp "$store/$path" "$wt/$path"
  done < "$ROOT/tools/multiversion/overrides-1.21.11.txt"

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
  cp "$fixes/CameraMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/CameraMixin.java"
  cp "$fixes/AmbienceModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/render/AmbienceModule.java"
  cp "$fixes/ShaderPassRenderState.java" "$wt/src/main/java/dev/tealaxdev/china/client/render/ShaderPassRenderState.java"
  cp "$fixes/BlurModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/render/BlurModule.java"
  cp "$fixes/PostProcessShaderPass.java" "$wt/src/main/java/dev/tealaxdev/china/client/render/PostProcessShaderPass.java"
  cp "$fixes/LoadingOverlayMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/LoadingOverlayMixin.java"
  cp "$fixes/ServerStateManager.java" "$wt/src/main/java/dev/tealaxdev/china/client/managers/ServerStateManager.java"
  cp "$fixes/AntiVanishModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/exploit/AntiVanishModule.java"

  # 26.1.2 features ported to 1.21.11. These are the same classes as HEAD
  # (same name, same behaviour) with only the version-specific API adapted.
  cp "$fixes/ItemComponentsBootstrapper.java" "$wt/src/main/java/dev/tealaxdev/china/client/bootstrap/ItemComponentsBootstrapper.java"
  cp "$fixes/IgnoreCommand.java" "$wt/src/main/java/dev/tealaxdev/china/client/commands/IgnoreCommand.java"
  cp "$fixes/IgnoresCommand.java" "$wt/src/main/java/dev/tealaxdev/china/client/commands/IgnoresCommand.java"
  cp "$fixes/IgnoreModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/misc/IgnoreModule.java"
  cp "$fixes/GhostBlockModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/exploit/GhostBlockModule.java"
  cp "$fixes/ItemFrameDupeModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/exploit/ItemFrameDupeModule.java"
  cp "$fixes/ElytraFollowerModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/movement/ElytraFollowerModule.java"
  cp "$fixes/ParityDump.java" "$wt/src/main/java/dev/tealaxdev/china/client/parity/ParityDump.java"
  cp "$fixes/LandingPredictor.java" "$wt/src/main/java/dev/tealaxdev/china/client/utils/movement/LandingPredictor.java"
  cp "$fixes/ModuleRegistry.java" "$wt/src/main/java/dev/tealaxdev/china/client/managers/ModuleRegistry.java"
  cp "$fixes/CommandRegistry.java" "$wt/src/main/java/dev/tealaxdev/china/client/managers/CommandRegistry.java"

  # Module binding refactor: the legacy store still carries the @Invoker-based
  # bindings. Overlay the refactored variants so 1.21.11 calls the mixin static
  # methods directly and produces no "Cannot remap cnclient$bindXXX" warnings.
  cp "$fixes/ModuleDependencies.java" "$wt/src/main/java/dev/tealaxdev/china/client/bootstrap/ModuleDependencies.java"
  cp "$fixes/LevelMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/LevelMixin.java"
  cp "$fixes/MinecraftMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/MinecraftMixin.java"
  cp "$fixes/MaterialMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/MaterialMixin.java"
  cp "$fixes/cnclient.mixins.json" "$wt/src/main/resources/cnclient.mixins.json"

  # Round 3 removed the dead `criticalAttackFlag` from AuraModule (HEAD source).
  # The legacy CriticalsModule still read it, so overlay the cleaned variant.
  cp "$fixes/CriticalsModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/combat/CriticalsModule.java"

  # Round 4 switched attack detection to the 26.1.2 ServerboundAttackPacket.
  # 1.21.11 still uses ServerboundInteractPacket — overlay the legacy variant.
  cp "$fixes/AntiWeaknessModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/combat/AntiWeaknessModule.java"
  cp "$fixes/MoreKBModule.java" "$wt/src/main/java/dev/tealaxdev/china/client/modules/combat/MoreKBModule.java"

  # Round 4 updated WindowMixin for the 26.1.2 GpuBackend ctor. 1.21.11 keeps
  # ScreenManager — overlay the pre-refactor variant.
  cp "$fixes/WindowMixin.java" "$wt/src/main/java/dev/tealaxdev/china/mixin/WindowMixin.java"

  for f in build.gradle gradle.properties settings.gradle .gitignore; do
    if [ -f "$store/$f" ]; then
      cp "$store/$f" "$wt/$f"
    fi
  done

  # Raise javac's error cap so a single compile surfaces every incompatible
  # file instead of hiding the rest behind "100 errors". Temp-only change,
  # applied after the legacy build.gradle is copied in.
  printf '\n// TEMP: surface all incompatibility errors in one pass\ntasks.withType(JavaCompile).configureEach { options.compilerArgs += ["-Xmaxerrs", "100000"] }\n' >> "$wt/build.gradle"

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

  # Verify the packaged manifest matches the target version. A stale
  # fabric.mod.json (e.g. 26.1.2 shipped inside the 1.21.11 jar) is unusable.
  local expected_mc expected_java
  if [ "$version" = "1.21.11" ]; then
    expected_mc="1.21.11"
    expected_java=">=21"
  else
    expected_mc="26.1.2"
    expected_java=">=25"
  fi
  local manifest
  manifest="$(unzip -p "$wt/build/libs/$jar" fabric.mod.json 2>/dev/null || true)"
  if [ -z "$manifest" ]; then
    echo "MANIFEST CHECK FAILED: fabric.mod.json missing from $jar" >&2
    exit 1
  fi
  if ! printf '%s' "$manifest" | grep -q "\"minecraft\"[[:space:]]*:[[:space:]]*\"$expected_mc\"" \
     || ! printf '%s' "$manifest" | grep -q "\"java\"[[:space:]]*:[[:space:]]*\"$expected_java\""; then
    echo "MANIFEST CHECK FAILED: $jar does not declare Minecraft $expected_mc / Java $expected_java" >&2
    echo "$manifest" | grep -E '"minecraft"|"java"' >&2
    exit 1
  fi
  echo "Manifest OK: Minecraft $expected_mc, Java $expected_java"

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
