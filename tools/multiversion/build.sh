#!/usr/bin/env bash
# Single-source, multi-version build.
#
# The authoritative source tree is src/. Version differences are expressed as
# line-level guards inside that tree (//#if MC_1_21_11 / //#else / //#endif).
# MultiversionTool.java materializes the requested version into a temporary worktree;
# only build configuration and a small set of resource files genuinely differ
# between targets and live in config/<version>/.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
TOOLS="$ROOT/tools/multiversion"

# The preprocessor is plain Java: only a JDK is required, no Node.js.
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/java}"
if [ ! -x "$JAVA_BIN" ]; then
  JAVA_BIN="$(command -v java || true)"
fi
if [ -z "$JAVA_BIN" ]; then
  echo "java not found; install a JDK 21+ or set JAVA_HOME." >&2
  exit 1
fi

# Pin the Gradle cache to the repository so every temporary worktree shares it.
# gradlew's own default is relative to its current APP_HOME, which is a fresh
# mktemp directory for each build here.
if [ -z "${GRADLE_USER_HOME:-}" ]; then
  GRADLE_USER_HOME="$ROOT/work/gradle-user-home"
fi
case "$GRADLE_USER_HOME" in
  /*) ;;
  *) GRADLE_USER_HOME="$(cd "$ROOT" && pwd -P)/$GRADLE_USER_HOME" ;;
esac
export GRADLE_USER_HOME
mkdir -p "$GRADLE_USER_HOME"

# Keep worktrees and Java/Gradle scratch files on the repository drive. Loom's
# jar-in-jar expansion can consume hundreds of MB and the system drive is small.
WORK_DIR="$ROOT/work"
mkdir -p "$WORK_DIR/worktrees" "$WORK_DIR/tmp"
export TMPDIR="$WORK_DIR/tmp"
export TEMP="$WORK_DIR/tmp"
export TMP="$WORK_DIR/tmp"
# Java on Windows accepts the E:/... form; cygpath -w backslashes get eaten
# when GRADLE_OPTS is parsed, so keep the forward-slash path here.
WIN_TMP="$WORK_DIR/tmp"
export GRADLE_OPTS="${GRADLE_OPTS:-} -Djava.io.tmpdir=$WIN_TMP"

JAR_LEGACY="cnclient-fabric-2.4.5-1.21.11.jar"
JAR_LEGACY_1218="cnclient-fabric-2.4.5-1.21.8.jar"
JAR_LEGACY_1215="cnclient-fabric-2.4.5-1.21.5.jar"
JAR_261="cnclient-fabric-2.4.5-26.1.jar"
JAR_262="cnclient-fabric-2.4.5-26.2.jar"
JAR_PORT="cnclient-fabric-2.4.5.jar"
WT=""

cleanup() {
  if [ -n "$WT" ]; then
    git -C "$ROOT" -c core.longpaths=true worktree remove --force "$WT" 2>/dev/null || true
  fi
  # Drop metadata for worktrees that were removed out from under git.
  git -C "$ROOT" worktree prune 2>/dev/null || true
}
trap cleanup EXIT

usage() {
  echo "Usage: ./tools/multiversion/build.sh [all|26.1.2|26.1|26.2|1.21.11|1.21.8|1.21.5]"
  exit 1
}

TARGET="${1:-all}"
case "$TARGET" in
  all|26.1.2|26.1|26.2|1.21.11|1.21.8|1.21.5) ;;
  *) usage ;;
esac

echo "=========================================="
echo "  CNClient single-source multi-version build"
echo "=========================================="

materialize() {
  local wt="$1" version="$2"

  # Collapse the version guards in a COPY. The repository source is never touched.
  "$JAVA_BIN" "$TOOLS/MultiversionTool.java" preprocess "$wt/src/main" "$version"

  # 26.1.2 needs no overlay: the repository root is its configuration. Every
  # other target has config/<version>/ with only the files that genuinely
  # differ (26.1/26.2 currently differ only in gradle metadata and
  # fabric.mod.json).
  local cfg="$TOOLS/config/$version"
  if [ -d "$cfg" ]; then
    for f in build.gradle gradle.properties settings.gradle; do
      if [ -f "$cfg/$f" ]; then
        cp "$cfg/$f" "$wt/$f"
      fi
    done
    if [ -f "$cfg/gradle/wrapper/gradle-wrapper.properties" ]; then
      cp "$cfg/gradle/wrapper/gradle-wrapper.properties" "$wt/gradle/wrapper/gradle-wrapper.properties"
    fi
    if [ -d "$cfg/libs" ]; then
      mkdir -p "$wt/libs"
      cp -R "$cfg/libs/." "$wt/libs/"
    fi
    local res="$cfg/resources/src/main/resources"
    if [ -d "$res" ]; then
      # Copy the three root resources explicitly - a stale repository copy would
      # make Loom see the wrong access-widener namespace.
      for f in cnclient.accesswidener cnclient.mixins.json fabric.mod.json; do
        if [ -f "$res/$f" ]; then
          cp -f "$res/$f" "$wt/src/main/resources/$f"
        fi
      done
      if [ -d "$res/assets" ]; then
        # Apply only overrides that genuinely differ from the shared tree:
        # an identical duplicate would silently shadow the main copy if that
        # copy changes later, and a stale one is exactly what shipped old
        # lang files. Keep config/<version>/ limited to real differences.
        local rel src_file dst_file
        while IFS= read -r rel; do
          src_file="$res/assets/$rel"
          dst_file="$wt/src/main/resources/assets/$rel"
          if [ -f "$dst_file" ] && cmp -s "$src_file" "$dst_file"; then
            continue
          fi
          mkdir -p "$(dirname "$dst_file")"
          cp -f "$src_file" "$dst_file"
        done < <(cd "$res/assets" && find . -type f | sed 's|^\./||')
      fi
    fi
  fi
  grep -q '^accessWidener ' "$wt/src/main/resources/cnclient.accesswidener" \
    || { echo "RESOURCE OVERLAY FAILED: access widener missing" >&2; exit 1; }

  # A trailing comma or other JSON typo in an overlaid resource would only
  # surface at client launch; fail the build while the worktree still exists.
  "$JAVA_BIN" "$TOOLS/MultiversionTool.java" check-json \
    "$wt/src/main/resources/fabric.mod.json" \
    "$wt/src/main/resources/cnclient.mixins.json"

  # Registered mixins/entrypoints must exist in this version's source, or the
  # client aborts at startup with "The specified mixin was not found".
  "$JAVA_BIN" "$TOOLS/MultiversionTool.java" validate "$wt/src/main/java" "$wt/src/main/resources"
}

# unzip is not installed in Git Bash on Windows; fall back to the JDK jar tool.
read_manifest() {
  local jarfile="$1" scratch manifest
  if command -v unzip >/dev/null 2>&1; then
    unzip -p "$jarfile" fabric.mod.json 2>/dev/null || true
    return
  fi
  scratch="$(mktemp -d "$WORK_DIR/tmp/manifest.XXXXXX")"
  manifest="$(cd "$scratch" && jar -xf "$jarfile" fabric.mod.json 2>/dev/null && cat fabric.mod.json || true)"
  rm -rf "$scratch"
  printf '%s' "$manifest"
}

# Locate the named Minecraft jar Loom resolved for this version: @Shadow and
# injector targets are verified against it after compilation.
find_loom_jar() {
  local version="$1" candidate
  # The mapped jar must come first: for 1.21.x the jar in the version folder is
  # still obfuscated, so no target class would be found and nothing checked.
  for candidate in \
    "$GRADLE_USER_HOME"/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/"$version"-*/minecraft-merged-*.jar \
    "$GRADLE_USER_HOME/caches/fabric-loom/$version/minecraft-merged.jar"; do
    if [ -f "$candidate" ]; then
      printf '%s' "$candidate"
      return 0
    fi
  done
  return 1
}

# Newest jar of an ASM module that Loom already downloaded.
find_asm_jar() {
  find "$GRADLE_USER_HOME/caches/modules-2/files-2.1/org.ow2.asm/$1" -name "$1-[0-9]*.jar" \
    ! -name '*-sources.jar' | awk -F/ '{print $NF " " $0}' | sort -V | tail -n 1 | cut -d' ' -f2-
}

# @Inject descriptors and @At targets compile fine against any Minecraft version;
# check the compiled mixins so a mismatch fails the build, not the client launch.
check_injectors() {
  local wt="$1" loom_jar="$2" separator=":" asm asm_tree
  asm="$(find_asm_jar asm)"
  asm_tree="$(find_asm_jar asm-tree)"
  case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
      separator=";"
      asm="$(cygpath -m "$asm")"
      asm_tree="$(cygpath -m "$asm_tree")"
      ;;
  esac
  "$JAVA_BIN" -cp "$asm$separator$asm_tree" "$TOOLS/MixinInjectorCheck.java" \
    "$wt/build/classes/java/main" "$loom_jar" "$wt/src/main/resources/cnclient.mixins.json"
}

# The access widener must ship in the runtime namespace of its Minecraft
# version - Fabric Loader rejects any other namespace in production
# ("Namespace (...) does not match current runtime namespace (...)").
# 26.x is unobfuscated (official namespace); the 1.21.x line runs intermediary.
read_aw_header() {
  local jarfile="$1" scratch header
  if command -v unzip >/dev/null 2>&1; then
    unzip -p "$jarfile" cnclient.accesswidener 2>/dev/null | head -n 1 || true
    return
  fi
  scratch="$(mktemp -d "$WORK_DIR/tmp/aw.XXXXXX")"
  header="$(cd "$scratch" && jar -xf "$jarfile" cnclient.accesswidener 2>/dev/null && head -n 1 cnclient.accesswidener || true)"
  rm -rf "$scratch"
  printf '%s' "$header"
}

build_version() {
  local version="$1" wt jar sources_jar expected_mc expected_java manifest manifest_file aw_header loom_jar
  wt="$(mktemp -d "$WORK_DIR/worktrees/tmp.XXXXXX")"
  WT="$wt"

  echo ""
  echo "--- Building Minecraft $version ---"
  git -C "$ROOT" -c core.longpaths=true worktree add --detach "$wt" HEAD >/dev/null

  materialize "$wt" "$version"

  # The legacy 1.21.x line is obfuscated (intermediary namespace, Java 21
  # bytecode); every 26.x target is unobfuscated (official namespace) and
  # targets Java 25.
  case "$version" in
    1.21.*)
      if [ -n "${JAVA_21_HOME:-}" ]; then
        export JAVA_HOME="$JAVA_21_HOME"
        export PATH="$JAVA_HOME/bin:$PATH"
      fi
      case "$version" in
        1.21.5) jar="$JAR_LEGACY_1215" ;;
        1.21.8) jar="$JAR_LEGACY_1218" ;;
        *) jar="$JAR_LEGACY" ;;
      esac
      expected_mc="$version"
      expected_java=">=21"
      ;;
    *)
      if [ -n "${JAVA_25_HOME:-}" ]; then
        export JAVA_HOME="$JAVA_25_HOME"
        export PATH="$JAVA_HOME/bin:$PATH"
      fi
      case "$version" in
        26.1.2) jar="$JAR_PORT" ;;
        26.1) jar="$JAR_261" ;;
        26.2) jar="$JAR_262" ;;
      esac
      expected_mc="$version"
      expected_java=">=25"
      ;;
  esac

  (cd "$wt" && ./gradlew build -x test --no-daemon)

  # A @Shadow/@Accessor member that no longer exists in this version's
  # Minecraft compiles fine and crashes the client at mixin load time; check
  # every registered mixin against the real jar. The jar exists after Loom ran.
  loom_jar="$(find_loom_jar "$version" || true)"
  if [ -n "$loom_jar" ]; then
    "$JAVA_BIN" "$TOOLS/MultiversionTool.java" verify-mixins \
      "$wt/src/main/java" "$loom_jar" "$wt/src/main/resources/cnclient.mixins.json"
    check_injectors "$wt" "$loom_jar"
  else
    echo "WARNING: no named Minecraft jar in the Loom cache; skipping mixin member verification" >&2
  fi

  # A stale fabric.mod.json would produce an unusable jar. Loom rewrites the
  # file with Gson when it injects the included jars, escaping '>=' as unicode
  # escapes, so validate the parsed JSON instead of grepping the raw text.
  manifest="$(read_manifest "$wt/build/libs/$jar")"
  if [ -z "$manifest" ]; then
    echo "MANIFEST CHECK FAILED: fabric.mod.json missing from $jar" >&2
    exit 1
  fi
  manifest_file="$(mktemp "$WORK_DIR/tmp/manifest.XXXXXX")"
  printf '%s' "$manifest" > "$manifest_file"
  if ! "$JAVA_BIN" "$TOOLS/MultiversionTool.java" check-manifest \
       "$manifest_file" "$expected_mc" "$expected_java"; then
    rm -f "$manifest_file"
    exit 1
  fi
  rm -f "$manifest_file"
  echo "Manifest OK: Minecraft $expected_mc, Java $expected_java"

  aw_header="$(read_aw_header "$wt/build/libs/$jar")"
  expected_aw="intermediary"
  case "$version" in
    26.*) expected_aw="official" ;;
  esac
  if ! printf '%s' "$aw_header" | grep -q "accessWidener[[:space:]]\+v2[[:space:]]\+$expected_aw"; then
    echo "ACCESS WIDENER CHECK FAILED: $jar does not ship the $expected_aw namespace" >&2
    echo "  header: ${aw_header:-<missing>}" >&2
    exit 1
  fi
  echo "Access widener OK: $expected_aw namespace"

  sources_jar="${jar%.jar}-sources.jar"
  if [ ! -f "$wt/build/libs/$sources_jar" ]; then
    echo "SOURCES JAR CHECK FAILED: expected $sources_jar from Gradle build" >&2
    exit 1
  fi

  mkdir -p "$ROOT/release"
  # Clear this version's previous artifacts first so a stale jar can never be
  # shipped next to (or instead of) the fresh one.
  rm -f "$ROOT/release/$jar" "$ROOT/release/$sources_jar"
  cp "$wt/build/libs/$jar" "$wt/build/libs/$sources_jar" "$ROOT/release/"
  echo "Release artifacts: $jar, $sources_jar"

  # Remove each worktree immediately: the EXIT trap only sees the last one when
  # build.sh is called with "all", so relying on it alone leaks temp worktrees.
  if ! git -C "$ROOT" -c core.longpaths=true worktree remove --force "$wt"; then
    echo "WARNING: could not remove temporary worktree $wt" >&2
  fi
  git -C "$ROOT" worktree prune 2>/dev/null || true
  WT=""
}

# How many versions to build at once. A build needs roughly 4 GB of RAM; CN_JOBS
# overrides the guess (CN_JOBS=1 restores the one-by-one build with live output).
default_jobs() {
  local mem_kb cpus jobs
  mem_kb="$(awk '/^MemTotal:/ {print $2}' /proc/meminfo 2>/dev/null || true)"
  if [ -z "$mem_kb" ]; then
    mem_kb=$(( $(sysctl -n hw.memsize 2>/dev/null || echo 0) / 1024 ))
  fi
  cpus="$(nproc 2>/dev/null || sysctl -n hw.ncpu 2>/dev/null || echo 2)"
  jobs=$(( mem_kb / 4194304 ))
  if [ "$jobs" -gt $(( cpus / 2 )) ]; then jobs=$(( cpus / 2 )); fi
  if [ "$jobs" -gt 6 ]; then jobs=6; fi
  if [ "$jobs" -lt 1 ]; then jobs=1; fi
  echo "$jobs"
}

# Each version runs as its own "build.sh <version>" with its own worktree and
# log; only the Gradle cache (which locks itself) is shared.
build_parallel() {
  local jobs="$1" logs="$WORK_DIR/logs" version failed=0
  shift
  mkdir -p "$logs"
  rm -f "$logs"/*.status
  echo "Building $# versions, $jobs at a time; logs in $logs"
  for version in "$@"; do
    while [ "$(jobs -rp | wc -l)" -ge "$jobs" ]; do
      sleep 2
    done
    echo "  started $version"
    (
      if bash "${BASH_SOURCE[0]}" "$version" >"$logs/build-$version.log" 2>&1; then
        echo ok >"$logs/$version.status"
        echo "  finished $version"
      else
        echo "  FAILED $version (see $logs/build-$version.log)"
      fi
    ) &
  done
  wait
  for version in "$@"; do
    if [ ! -f "$logs/$version.status" ]; then
      echo "" >&2
      echo "--- last lines of $version ---" >&2
      tail -n 30 "$logs/build-$version.log" >&2
      failed=1
    fi
  done
  return "$failed"
}

JOBS="${CN_JOBS:-$(default_jobs)}"
if [ "$TARGET" = "all" ] && [ "$JOBS" -gt 1 ]; then
  VERSIONS=(26.1.2 26.1 26.2 1.21.11 1.21.8)
  if compgen -G "$TOOLS/config/1.21.5/libs/*.jar" >/dev/null; then
    VERSIONS+=(1.21.5)
  else
    echo "WARNING: 1.21.5 libs missing in tools/multiversion/config/1.21.5/libs; skipping 1.21.5" >&2
  fi
  build_parallel "$JOBS" "${VERSIONS[@]}"
else
  if [ "$TARGET" = "all" ] || [ "$TARGET" = "26.1.2" ]; then
    build_version "26.1.2"
  fi
  if [ "$TARGET" = "all" ] || [ "$TARGET" = "26.1" ]; then
    build_version "26.1"
  fi
  if [ "$TARGET" = "all" ] || [ "$TARGET" = "26.2" ]; then
    build_version "26.2"
  fi
  if [ "$TARGET" = "all" ] || [ "$TARGET" = "1.21.11" ]; then
    build_version "1.21.11"
  fi
  if [ "$TARGET" = "all" ] || [ "$TARGET" = "1.21.8" ]; then
    build_version "1.21.8"
  fi
  if [ "$TARGET" = "all" ] || [ "$TARGET" = "1.21.5" ]; then
    if compgen -G "$TOOLS/config/1.21.5/libs/*.jar" >/dev/null; then
      build_version "1.21.5"
    else
      echo "WARNING: 1.21.5 libs missing in tools/multiversion/config/1.21.5/libs; skipping 1.21.5" >&2
    fi
  fi
fi

echo ""
echo "=========================================="
echo "  ALL BUILDS COMPLETED SUCCESSFULLY!"
echo "=========================================="
ls -lh "$ROOT"/release/*.jar
